import { useState } from 'react'
import { Evoluciones, Imagenes, Laboratorios, useDatos } from './comunes'

const SECCIONES = ['Evoluciones', 'Análisis de laboratorio', 'Imágenes']

function MisLaboratorios() {
  const [datos] = useDatos('/mi/laboratorios')
  return datos && <Laboratorios items={datos} />
}

function MisImagenes() {
  const [datos] = useDatos('/mi/imagenes')
  return datos && <Imagenes items={datos} urlDe={(id) => `/api/mi/imagenes/${id}/archivo`} />
}

export default function Paciente() {
  const [seccion, setSeccion] = useState(SECCIONES[0])
  return (
    <div className="layout">
      <nav className="menu">
        {SECCIONES.map((s) => (
          <button key={s} className={s === seccion ? 'activo' : ''} onClick={() => setSeccion(s)}>{s}</button>
        ))}
      </nav>
      <main>
        <h2>{seccion}</h2>
        {seccion === SECCIONES[0] && <Evoluciones ruta="/mi/evoluciones" />}
        {seccion === SECCIONES[1] && <MisLaboratorios />}
        {seccion === SECCIONES[2] && <MisImagenes />}
      </main>
    </div>
  )
}
