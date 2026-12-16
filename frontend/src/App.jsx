import { useEffect, useState } from 'react'
import { api } from './api'
import Login from './pages/Login'
import Paciente from './pages/Paciente'
import Profesional from './pages/Profesional'

export default function App() {
  const [sesion, setSesion] = useState(undefined)
  const [inicio, setInicio] = useState(0)

  useEffect(() => {
    api.get('/auth/me').then(setSesion).catch(() => setSesion(null))
  }, [])

  if (sesion === undefined) return null
  if (sesion === null) return <Login onLogin={setSesion} />

  const salir = () => api.post('/auth/logout').then(() => setSesion(null))
  const Home = sesion.rol === 'PACIENTE' ? Paciente : Profesional

  return (
    <>
      <header>
        <strong>Historia Clínica Digital</strong>
        <button onClick={() => setInicio(inicio + 1)}>Inicio</button>
        <span className="usuario">{sesion.nombre}</span>
        <button onClick={salir}>Cerrar sesión</button>
      </header>
      <Home key={inicio} sesion={sesion} />
    </>
  )
}
