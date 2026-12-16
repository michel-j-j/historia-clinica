// Saca una "foto" de todo lo que devuelve la API, para comparar SQL contra MongoDB.
import fs from 'fs'
import { createHash } from 'crypto'
const B = 'http://localhost:8080/api'
const login = await fetch(B + '/auth/login', { method: 'POST', headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ dni: '20000000', password: 'demo1234', rol: 'PROFESIONAL' }) })
if (!login.ok) throw new Error('login ' + login.status)
const h = { cookie: login.headers.get('set-cookie').split(';')[0] }
const get = async (r) => { const x = await fetch(B + r, { headers: h }); if (!x.ok) throw new Error(r + ' ' + x.status); return x.json() }
const foto = { pacientes: await get('/pacientes'), internados: await get('/internados'), historias: [] }
for (const p of foto.pacientes.contenido) {
  const b = '/pacientes/' + p.id
  const imagenes = await get(b + '/imagenes')
  for (const i of imagenes) {
    const x = await fetch(`${B}${b}/imagenes/${i.id}/archivo`, { headers: h })
    i.sha256 = createHash('sha256').update(Buffer.from(await x.arrayBuffer())).digest('hex')
  }
  foto.historias.push({ evoluciones: await get(b + '/evoluciones'), laboratorios: await get(b + '/laboratorios'),
    prescripciones: await get(b + '/prescripciones'), imagenes,
    csv: await (await fetch(`${B}${b}/exportacion?formato=CSV`, { headers: h })).text() })
}
fs.writeFileSync(process.argv[2], JSON.stringify(foto, null, 2))
console.log('foto ok:', foto.historias.length, 'historias')
