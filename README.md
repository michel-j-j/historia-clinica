# Historia Clínica Digital — rama `nosql`

TP Grupal (UNRN, Lic. en Sistemas). Esta rama usa **MongoDB + Spring Data MongoDB**. La versión con **PostgreSQL** está en la rama [`sql`](../../tree/sql).

**Cómo se hizo la migración: [docs/MIGRACION.md](docs/MIGRACION.md)**

- Back-end: Java 17, Spring Boot 4, Spring Security (JWT en cookie HttpOnly)
- Front-end: React 19 + Vite
- Tiempo real: Server-Sent Events

## Cómo levantarla

Requisitos: Docker, JDK 17 o superior, Node 20.19 o superior.

```bash
git checkout nosql

# 1. Base de datos
docker compose up -d --wait

# 2. Back-end, con usuarios de ejemplo (puerto 8080)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo

# 3. Front-end, en otra terminal (puerto 5173)
cd frontend
npm ci
npm run dev
```

Abrir http://localhost:5173

| Rol | DNI | Contraseña |
|---|---|---|
| Profesional | 20000000 | demo1234 |
| Paciente | 30000000 | demo1234 |

Para ver los signos vitales moviéndose: entrar como profesional a **Internados** y correr `node scripts/simular-signos.mjs`.

## Tests y cobertura

```bash
docker compose up -d --wait
cd backend
./mvnw verify
```

Los tests usan MongoDB: antes hay que levantarlo con `docker compose up -d --wait` (usan la base `historia_clinica_test`, no tocan tus datos). El build **falla si la cobertura de líneas o de ramas baja del 100%**. El reporte queda en `backend/target/site/jacoco/index.html`.

## Dónde está cada requerimiento

| # | Requerimiento | Código | Test |
|---|---|---|---|
| 1 | El paciente ve su historia clínica | `web/PacienteController` | `web/HistoriaClinicaTest` |
| 2 | Ve qué profesional cargó cada registro | `web/Dtos` | `web/HistoriaClinicaTest` |
| 3 | Restricciones médicas | `model/RestriccionMedica`, `service/PacienteService` | `web/HistoriaClinicaTest` |
| 4 | Prescripciones | `service/PrescripcionService` | `web/HistoriaClinicaTest` |
| 5 | DNI único | `model/Paciente`, `model/Profesional` | `web/DniUnicoTest` |
| 6 | Peso obligatorio en cada evolución | `service/EvolucionService` | `web/EvolucionesTest` |
| 7 | Edición solo por 30 minutos | `model/Evolucion` | `model/EvolucionTest`, `web/EvolucionesTest` |
| 8 | Autenticación y roles | `security/` | `security/AutenticacionYRolesTest` |
| 9 | Exportar PDF, CSV, XLS | `service/ExportacionService` | `web/ExportacionTest` |
| 10 | Signos vitales en tiempo real | `service/SignosVitalesService` | `web/SignosVitalesTest` |

## Alcance

Es un proyecto académico. Antes de usarlo con datos reales faltaría, entre otras cosas: HTTPS, un `JWT_SECRET` propio, auditoría de accesos, migraciones de esquema versionadas y cumplir la normativa de datos de salud (Ley 25.326 y 26.529).
