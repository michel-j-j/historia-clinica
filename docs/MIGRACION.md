# Migración de PostgreSQL a MongoDB

Cómo se hizo, por qué, y cómo se comprobó que todo sigue funcionando. La versión SQL de partida es el commit [`ecd67d0`](https://github.com/michel-j-j/historia-clinica/commit/ecd67d0a108b181a18ee5b785bca3cda64e8c158) (rama `sql`).

Para ver la migración completa en un solo diff: [comparar `sql` con `nosql`](https://github.com/michel-j-j/historia-clinica/compare/sql...nosql).

## 1. La idea en una frase

Primero se cubrió el 100% del código con tests sobre SQL, después se cambió **solo la capa de persistencia**, y por último se corrieron **los mismos tests, sin modificarlos**, contra MongoDB.

## 2. Qué cambió y qué no

| Capa | ¿Cambió? |
|---|---|
| Controllers (`web/`) | No |
| Servicios (`service/`) | No |
| Seguridad (`security/`) | No |
| Front-end | No |
| Tests que ya existían | No (se agregó `MongoConfigTest`) |
| Modelo (`model/`) | Solo las anotaciones de mapeo, más `isNew()` en `SignoVital` |
| Repositorios (`repository/`) | Sí: la interfaz base y el almacenamiento de archivos |
| `pom.xml`, properties, docker-compose | Sí |

## 3. Procedimiento

1. **Terminar la versión SQL con 100% de cobertura** de líneas y de ramas. JaCoCo está configurado para que `mvn verify` falle si baja.
2. **Fijar el punto de partida**: commit `ecd67d0`. La rama `nosql` nace de ahí.
3. **Diseñar los documentos**: decidir qué se embebe y qué se referencia (sección 4).
4. **Cambiar dependencias**: `spring-boot-starter-data-jpa` + driver de PostgreSQL por `spring-boot-starter-data-mongodb`.
5. **Cambiar los mapeos** del modelo (sección 5).
6. **Cambiar los repositorios** de `JpaRepository` a `MongoRepository`. Los *query methods* (`findByDni`, `findByPacienteOrderByFechaDesc`, etc.) quedaron **idénticos**: Spring Data deriva la consulta del nombre del método en los dos casos.
7. **Reemplazar el almacenamiento de imágenes**: de una columna `bytea` a GridFS. Como los servicios dependen de la interfaz `AlmacenDeArchivos`, solo se escribió otra implementación.
8. **Recuperar lo que SQL daba por defecto**: índices únicos y transacciones (sección 6).
9. **Correr la suite** contra MongoDB y corregir lo que fallara (sección 8).
10. **Migrar los datos** con `scripts/migrar-datos/migrar.mjs` y comparar (sección 9).

## 4. Diseño: embeber o referenciar

| SQL | MongoDB | Decisión |
|---|---|---|
| `paciente` | `pacientes` | Colección, índice único en `dni` |
| `profesional` | `profesionales` | Colección, índice único en `dni` |
| `restriccion_medica` | `pacientes.restricciones[]` | **Embebida**: son pocas y se leen siempre con el paciente |
| `resultado_laboratorio` | `laboratorios.resultados[]` | **Embebida**: no tienen sentido fuera de su estudio |
| `evolucion` | `evoluciones` | **Referenciada**: crece sin límite y se pagina |
| `laboratorio` | `laboratorios` | **Referenciada**: crece con el tiempo |
| `imagen` | `imagenes` | **Referenciada**: metadatos en la colección, binario en GridFS |
| `prescripcion` | `prescripciones` | **Referenciada**: crece con el tiempo |
| `archivo` | `fs.files` + `fs.chunks` | **GridFS** |
| `signo_vital` | `signosVitales` | **Time series collection**: mediciones ordenadas en el tiempo |

La regla general: se embebe lo que es poco y se lee junto; se referencia lo que crece sin límite.

## 5. Antes y después

Mapeo de una entidad (`Evolucion`):

```java
// SQL                                         // MongoDB
@Entity                                        @Document("evoluciones")
@Table(name = "evolucion")
public class Evolucion {                       public class Evolucion {
    @Id                                            @Id
    private String id;                             private String id;

    @ManyToOne(fetch = FetchType.LAZY)             @DocumentReference
    private Paciente paciente;                     private Paciente paciente;

    @Column(length = 5000, nullable = false)
    private String texto;                          private String texto;
}                                              }
```

Una fila y su documento equivalente:

```
evolucion
id   | paciente_id | profesional_id | texto   | peso | creada_en
e-1  | p-1         | m-1            | Control | 81.4 | 2026-12-15 10:00
```

```json
{
  "_id": "e-1",
  "paciente": "p-1",
  "profesional": "m-1",
  "texto": "Control",
  "peso": 81.4,
  "creadaEn": { "$date": "2026-12-15T10:00:00Z" }
}
```

Un detalle que simplificó mucho: los ids son UUID generados en la aplicación, así que son los mismos en las dos bases.

## 6. Lo que SQL hacía solo y acá hay que pedir

- **Unicidad.** En SQL es un `UNIQUE` en la columna. En MongoDB es un índice único: `@Indexed(unique = true)` **y además** `spring.data.mongodb.auto-index-creation=true`, porque Spring Data no crea índices por defecto. Lo verifica `MongoConfigTest.elIndiceUnicoDeDniExisteDeVerdad`.
- **Transacciones.** `@Transactional` no hace nada en MongoDB hasta que se declara un `MongoTransactionManager` (`config/MongoConfig`), y MongoDB tiene que correr como *replica set*, aunque sea de un nodo (ver `docker-compose.yml`). Lo verifica `MongoConfigTest.siLaTransaccionFallaNoQuedaLaEvolucion`.
- **Creación de estructuras.** Hibernate creaba las tablas. Una time series collection hay que crearla explícitamente antes del primer insert (`config/MongoConfig`).
- **Integridad referencial.** No hay foreign keys. La existencia del paciente y del profesional se valida en los servicios, antes de guardar.

## 7. Cómo se habla con cada base de datos

**SQL.** El código llama a un repositorio de Spring Data JPA, que usa el `EntityManager`. Hibernate traduce la operación a SQL y la ejecuta por JDBC.

**MongoDB.** El código llama a un repositorio de Spring Data MongoDB, que usa `MongoTemplate`. Este convierte el objeto a un documento BSON y lo manda al servidor con el driver oficial de Java.

| Llamada en el código | Con JPA | Con MongoDB | Documentación oficial |
|---|---|---|---|
| `save(paciente)` | `persist` o `merge` → `INSERT` / `UPDATE` | `insert` o reemplazo con upsert | [JPA: guardar entidades](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) · [MongoDB: guardar documentos](https://docs.spring.io/spring-data/mongodb/reference/mongodb/template-crud-operations.html) |
| `findByDni(dni)` | `SELECT ... WHERE dni = ?` | `find({ dni: ... })` | [JPA: query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · [MongoDB: query methods](https://docs.spring.io/spring-data/mongodb/reference/mongodb/repositories/query-methods.html) |
| `findByPaciente(p, pageable)` | `WHERE paciente_id = ? ... LIMIT ? OFFSET ?` | `find({ paciente: id }).skip().limit()` | [Paginación en Spring Data](https://docs.spring.io/spring-data/commons/reference/repositories/query-methods-details.html) |
| leer `evolucion.getProfesional()` | carga del proxy LAZY o `JOIN` | segunda consulta por `_id` | [`@DocumentReference`](https://docs.spring.io/spring-data/mongodb/reference/mongodb/mapping/document-references.html) |
| `@Transactional` | `JpaTransactionManager` | `MongoTransactionManager` | [Transacciones en Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/mongodb/client-session-transactions.html) |
| `almacen.guardar(bytes)` | `INSERT` en `archivo` | `GridFsTemplate.store` | [GridFS](https://www.mongodb.com/docs/manual/core/gridfs/) |

Más lectura oficial: [índices únicos](https://www.mongodb.com/docs/manual/core/index-unique/) · [time series collections](https://www.mongodb.com/docs/manual/core/timeseries-collections/) · [modelado de datos](https://www.mongodb.com/docs/manual/data-modeling/) · [especificación de Jakarta Persistence](https://jakarta.ee/specifications/persistence/).

## 8. Un problema real que encontraron los tests

Con todo compilando, fallaban los dos tests que registran signos vitales (respondían 409 en lugar de 201).

**Causa:** nuestros objetos se crean con el id ya asignado. Spring Data MongoDB interpreta que un objeto con id no es nuevo, y entonces `save()` hace un *upsert* en vez de un *insert*. Las time series collections no soportan ese upsert.

**Solución:** `SignoVital` implementa `Persistable` y devuelve `true` en `isNew()`, porque una medición nunca se modifica. Así `save()` hace un insert, sin tocar el servicio.

Sin los tests escritos antes de migrar, esto habría aparecido recién usando la pantalla de internados.

## 9. Cómo nos aseguramos de que todo sigue funcionando

1. **La misma suite de tests**, sin modificar, pasa en las dos ramas, con 100% de cobertura de líneas y de ramas. Corre en GitHub Actions en cada push.
2. **Tests nuevos para lo específico de MongoDB**: índice único, rollback de transacciones, time series y GridFS.
3. **Comparación con datos migrados.** Se cargaron datos en la versión SQL (evoluciones, laboratorio, imagen, prescripción, restricciones, signos vitales), se corrió el script de migración y se compararon las respuestas de la API de ambas versiones: pacientes, internados, historias, exportación CSV y hash de la imagen. **Fueron idénticas.**
4. **Recorrido en navegador** de los 10 requerimientos, con el mismo script, contra PostgreSQL y contra MongoDB.

Los puntos 1 y 2 quedan automatizados en el repo. Los puntos 3 y 4 se corrieron durante la migración en GitHub Actions.

## 10. Cómo repetir la migración de datos

Con PostgreSQL con datos (rama `sql`) y MongoDB levantado (rama `nosql`):

```bash
cd scripts/migrar-datos
npm ci
npm start                   # se detiene si MongoDB ya tiene datos
npm start -- --reemplazar   # borra la base de destino y migra de nuevo
```

El script compara la cantidad de filas de cada tabla con la cantidad de documentos de cada colección y falla si no coinciden.
