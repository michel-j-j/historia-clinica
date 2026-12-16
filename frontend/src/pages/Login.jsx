import { useState } from 'react'
import { api } from '../api'

export default function Login({ onLogin }) {
  const [datos, setDatos] = useState({ dni: '', password: '', rol: 'PROFESIONAL' })
  const [error, setError] = useState('')
  const cambiar = (e) => setDatos({ ...datos, [e.target.name]: e.target.value })

  async function entrar(e) {
    e.preventDefault()
    setError('')
    try {
      onLogin(await api.post('/auth/login', datos))
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <form className="card form login" onSubmit={entrar}>
      <h3>Historia Clínica Digital</h3>
      <label>Ingresar como
        <select name="rol" value={datos.rol} onChange={cambiar}>
          <option value="PROFESIONAL">Profesional</option>
          <option value="PACIENTE">Paciente</option>
        </select>
      </label>
      <label>DNI
        <input name="dni" value={datos.dni} onChange={cambiar} required />
      </label>
      <label>Contraseña
        <input name="password" type="password" value={datos.password} onChange={cambiar} required />
      </label>
      <button>Ingresar</button>
      {error && <span className="error">{error}</span>}
    </form>
  )
}
