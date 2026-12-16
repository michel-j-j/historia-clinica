// Copia todos los datos de PostgreSQL (rama sql) a MongoDB (rama nosql).
//   npm start                  -> se detiene si MongoDB ya tiene datos
//   npm start -- --reemplazar  -> borra la base de destino y vuelve a migrar
import pg from 'pg'
import { MongoClient, GridFSBucket } from 'mongodb'
import { pipeline } from 'stream/promises'
import { Readable } from 'stream'

const PG_URL = process.env.PG_URL ?? 'postgres://historia:historia@localhost:5432/historia_clinica'
const MONGO_URL = process.env.MONGODB_URI ?? 'mongodb://localhost:27017/historia_clinica?directConnection=true'

const sql = new pg.Client({ connectionString: PG_URL })
const mongo = new MongoClient(MONGO_URL)
await sql.connect()
await mongo.connect()
const db = mongo.db()
const filas = async (consulta) => (await sql.query(consulta)).rows

try {
  const existentes = (await db.listCollections().toArray()).map((c) => c.name)
  if (process.argv.includes('--reemplazar')) {
    await db.dropDatabase()
  } else {
    for (const nombre of existentes.filter((n) => !n.startsWith('system.'))) {
      if (await db.collection(nombre).findOne()) {
        throw new Error(`La colección "${nombre}" ya tiene datos. Corré: npm start -- --reemplazar`)
      }
    }
  }

  const ref = (f) => ({ paciente: f.paciente_id, profesional: f.profesional_id })
  const restricciones = await filas('select * from restriccion_medica order by paciente_id, orden')
  const resultados = await filas('select * from resultado_laboratorio order by laboratorio_id, orden')

  // tabla SQL -> [colección, documentos]
  const plan = {
    profesional: ['profesionales', (await filas('select * from profesional')).map((f) => ({
      _id: f.id, dni: f.dni, nombre: f.nombre, apellido: f.apellido,
      matricula: f.matricula, passwordHash: f.password_hash,
    }))],
    // Las restricciones dejan de ser una tabla: quedan embebidas en su paciente.
    paciente: ['pacientes', (await filas('select * from paciente')).map((f) => ({
      _id: f.id, dni: f.dni, nombre: f.nombre, apellido: f.apellido, passwordHash: f.password_hash,
      ...(f.peso === null ? {} : { peso: f.peso }), internado: f.internado,
      restricciones: restricciones.filter((r) => r.paciente_id === f.id).map((r) => ({
        tipo: r.tipo, descripcion: r.descripcion, fecha: r.fecha, profesional: r.profesional_id,
      })),
    }))],
    evolucion: ['evoluciones', (await filas('select * from evolucion')).map((f) => ({
      _id: f.id, ...ref(f), texto: f.texto, peso: f.peso, creadaEn: f.creada_en,
    }))],
    // Los resultados también quedan embebidos, dentro de su estudio.
    laboratorio: ['laboratorios', (await filas('select * from laboratorio')).map((f) => ({
      _id: f.id, ...ref(f), nombre: f.nombre, fecha: f.fecha,
      resultados: resultados.filter((r) => r.laboratorio_id === f.id)
        .map((r) => ({ parametro: r.parametro, valor: r.valor, unidad: r.unidad })),
    }))],
    imagen: ['imagenes', (await filas('select * from imagen')).map((f) => ({
      _id: f.id, ...ref(f), descripcion: f.descripcion, contentType: f.content_type,
      archivoId: f.archivo_id, fecha: f.fecha,
    }))],
    prescripcion: ['prescripciones', (await filas('select * from prescripcion')).map((f) => ({
      _id: f.id, ...ref(f), medicamento: f.medicamento, dosis: f.dosis, unidad: f.unidad,
      frecuencia: f.frecuencia, indicacion: f.indicacion, fecha: f.fecha,
    }))],
    signo_vital: ['signosVitales', (await filas('select * from signo_vital')).map((f) => ({
      _id: f.id, pacienteId: f.paciente_id, fecha: f.fecha,
      frecuenciaCardiaca: f.frecuencia_cardiaca, presionSistolica: f.presion_sistolica,
      presionDiastolica: f.presion_diastolica, saturacion: f.saturacion, temperatura: f.temperatura,
    }))],
  }

  const actuales = (await db.listCollections().toArray()).map((c) => c.name)
  if (!actuales.includes('signosVitales')) {
    await db.createCollection('signosVitales', { timeseries: { timeField: 'fecha', metaField: 'pacienteId' } })
  }
  await db.collection('pacientes').createIndex({ dni: 1 }, { unique: true, name: 'dni' })
  await db.collection('profesionales').createIndex({ dni: 1 }, { unique: true, name: 'dni' })

  let ok = true
  const informar = (origen, destino, antes, despues) => {
    ok &&= antes === despues
    console.log(`${antes === despues ? '✔' : '✘'} ${origen.padEnd(14)} ${String(antes).padStart(6)}  ->  ${destino.padEnd(16)} ${String(despues).padStart(6)}`)
  }

  for (const [tabla, [coleccion, docs]] of Object.entries(plan)) {
    if (docs.length > 0) await db.collection(coleccion).insertMany(docs)
    const [{ n }] = await filas(`select count(*)::int as n from ${tabla}`)
    informar(tabla, coleccion, n, (await db.collection(coleccion).find().toArray()).length)
  }

  // Archivos: de una columna bytea a GridFS, conservando el id como filename.
  const bucket = new GridFSBucket(db)
  const archivos = await filas('select id, contenido from archivo')
  for (const a of archivos) {
    await pipeline(Readable.from([a.contenido]), bucket.openUploadStream(a.id))
  }
  informar('archivo', 'fs.files (GridFS)', archivos.length, (await bucket.find().toArray()).length)

  if (!ok) throw new Error('Los totales no coinciden, revisar la migración')
  console.log('\nMigración completa.')
} catch (e) {
  console.error(e.message)
  process.exitCode = 1
} finally {
  await sql.end()
  await mongo.close()
}
