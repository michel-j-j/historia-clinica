// Simula un monitor: manda signos vitales de todos los internados cada 3 segundos.
// Uso: node scripts/simular-signos.mjs   (con el back-end levantado con el perfil demo)
const URL_BASE = process.env.API ?? 'http://localhost:8080/api'
const dni = process.env.DNI ?? '20000000'
const password = process.env.PASSWORD ?? 'demo1234'

const login = await fetch(`${URL_BASE}/auth/login`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ dni, password, rol: 'PROFESIONAL' }),
})
if (!login.ok) throw new Error(`No se pudo iniciar sesión (${login.status})`)
const cookie = login.headers.get('set-cookie').split(';')[0]
const entre = (min, max) => Math.round(min + Math.random() * (max - min))

async function tanda() {
  const internados = await (await fetch(`${URL_BASE}/internados`, { headers: { cookie } })).json()
  for (const p of internados) {
    const medicion = {
      frecuenciaCardiaca: entre(58, 105), presionSistolica: entre(105, 140),
      presionDiastolica: entre(65, 90), saturacion: entre(93, 100), temperatura: entre(360, 379) / 10,
    }
    const res = await fetch(`${URL_BASE}/pacientes/${p.id}/signos`, {
      method: 'POST', headers: { cookie, 'Content-Type': 'application/json' }, body: JSON.stringify(medicion),
    })
    console.log(res.status, p.nombre, medicion)
  }
  if (internados.length === 0) console.log('No hay pacientes internados.')
  setTimeout(tanda, 3000)
}
tanda()
