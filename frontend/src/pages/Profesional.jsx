import { useEffect, useState } from 'react'
import { api, fecha } from '../api'
import { Evoluciones, Formulario, Imagenes, Laboratorios, useDatos } from './comunes'

const SECCIONES = ['Evoluciones', 'Laboratorio', 'Imágenes', 'Restricciones', 'Prescripciones', 'Exportar']

export default function Profesional({ sesion }) {
  const [vista, setVista] = useState('buscar')
  const [paciente, setPaciente] = useState(null)
  const [seccion, setSeccion] = useState(SECCIONES[0])

  const ir = (v) => { setVista(v); setPaciente(null) }
  const abrir = (p) => { setPaciente(p); setSeccion(SECCIONES[0]); setVista('ficha') }

  return (
    <div className="layout">
      <nav className="menu">
        <button className={vista === 'buscar' ? 'activo' : ''} onClick={() => ir('buscar')}>Buscar paciente</button>
        <button className={vista === 'alta' ? 'activo' : ''} onClick={() => ir('alta')}>Nuevo paciente</button>
        <button className={vista === 'profesional' ? 'activo' : ''} onClick={() => ir('profesional')}>Nuevo profesional</button>
        <button className={vista === 'internados' ? 'activo' : ''} onClick={() => ir('internados')}>Internados</button>
        {paciente && <hr style={{ width: '100%' }} />}
        {paciente && SECCIONES.map((s) => (
          <button key={s} className={s === seccion ? 'activo' : ''} onClick={() => setSeccion(s)}>{s}</button>
        ))}
      </nav>
      <main>
        {vista === 'buscar' && <Buscador onElegir={abrir} />}
        {vista === 'alta' && (
          <Formulario titulo="Nuevo paciente" boton="Registrar"
            campos={[
              { name: 'dni', label: 'DNI' },
              { name: 'nombre', label: 'Nombre' },
              { name: 'apellido', label: 'Apellido' },
              { name: 'password', label: 'Contraseña inicial (8 caracteres o más)', type: 'password', minLength: 8 },
            ]}
            enviar={(v) => api.post('/pacientes', v)} />
        )}
        {vista === 'profesional' && (
          <Formulario titulo="Nuevo profesional" boton="Registrar"
            campos={[
              { name: 'dni', label: 'DNI' },
              { name: 'nombre', label: 'Nombre' },
              { name: 'apellido', label: 'Apellido' },
              { name: 'matricula', label: 'Matrícula' },
              { name: 'password', label: 'Contraseña inicial (8 caracteres o más)', type: 'password', minLength: 8 },
            ]}
            enviar={(v) => api.post('/profesionales', v)} />
        )}
        {vista === 'internados' && <Internados />}
        {vista === 'ficha' && (
          <Ficha paciente={paciente} seccion={seccion} sesion={sesion} onCambio={setPaciente} />
        )}
      </main>
    </div>
  )
}

function Buscador({ onElegir }) {
  const [texto, setTexto] = useState('')
  const [pagina, setPagina] = useState(0)
  const [datos] = useDatos(`/pacientes?q=${encodeURIComponent(texto)}&pagina=${pagina}`)
  return (
    <>
      <h2>Pacientes</h2>
      <input placeholder="Buscar por nombre, apellido o DNI" value={texto}
        onChange={(e) => { setTexto(e.target.value); setPagina(0) }} />
      <div style={{ marginTop: '1rem' }}>
        {datos?.contenido.map((p) => (
          <div className="card fila" key={p.id}>
            <span><strong>{p.apellido}, {p.nombre}</strong> <span className="meta">DNI {p.dni}{p.internado ? ' · Internado' : ''}</span></span>
            <button style={{ marginLeft: 'auto' }} onClick={() => onElegir(p)}>Abrir historia clínica</button>
          </div>
        ))}
        {datos?.total === 0 && <p className="meta">No hay pacientes que coincidan.</p>}
        {datos && datos.totalPaginas > 1 && (
          <div className="fila">
            <button disabled={pagina === 0} onClick={() => setPagina(pagina - 1)}>Anterior</button>
            <button disabled={pagina + 1 >= datos.totalPaginas} onClick={() => setPagina(pagina + 1)}>Siguiente</button>
          </div>
        )}
      </div>
    </>
  )
}

function Ficha({ paciente, seccion, sesion, onCambio }) {
  const base = `/pacientes/${paciente.id}`
  const [error, setError] = useState('')
  const internar = () => api.put(`${base}/internacion`, { internado: !paciente.internado })
    .then((p) => { onCambio(p); setError('') }).catch((e) => setError(e.message))
  return (
    <>
      <div className="fila">
        <h2>{paciente.nombre} {paciente.apellido}</h2>
        <span className="meta">DNI {paciente.dni}{paciente.peso ? ` · ${paciente.peso} kg` : ''}</span>
        <button style={{ marginLeft: 'auto' }} onClick={internar}>{paciente.internado ? 'Dar de alta' : 'Internar'}</button>
      </div>
      {error && <p className="error">{error}</p>}
      {paciente.restricciones.length > 0 && (
        <div className="alerta">
          <strong>Restricciones:</strong> {paciente.restricciones.map((r) => `${r.tipo}: ${r.descripcion}`).join(' · ')}
        </div>
      )}
      {seccion === 'Evoluciones' && <SeccionEvoluciones base={base} sesion={sesion} paciente={paciente} onCambio={onCambio} />}
      {seccion === 'Laboratorio' && <SeccionLaboratorio base={base} />}
      {seccion === 'Imágenes' && <SeccionImagenes base={base} />}
      {seccion === 'Restricciones' && <SeccionRestricciones base={base} paciente={paciente} onCambio={onCambio} />}
      {seccion === 'Prescripciones' && <SeccionPrescripciones base={base} />}
      {seccion === 'Exportar' && (
        <div className="card">
          <h3>Exportar historia clínica</h3>
          <div className="fila">
            {['PDF', 'CSV', 'XLS'].map((f) => (
              <a key={f} href={`/api${base}/exportacion?formato=${f}`} download>Descargar {f}</a>
            ))}
          </div>
        </div>
      )}
    </>
  )
}

function SeccionEvoluciones({ base, sesion, paciente, onCambio }) {
  const [editando, setEditando] = useState(null)
  const [version, setVersion] = useState(0)
  async function guardar(v) {
    const cuerpo = { texto: v.texto, peso: Number(v.peso) }
    if (editando) await api.put(`/evoluciones/${editando.id}`, cuerpo)
    else await api.post(`${base}/evoluciones`, cuerpo)
    setEditando(null)
    setVersion((n) => n + 1)
    onCambio(await api.get(base))
  }
  return (
    <>
      <Formulario key={editando?.id ?? 'nueva'}
        titulo={editando ? 'Editar evolución' : 'Nueva evolución'}
        inicial={editando ?? {}}
        onCancelar={editando ? () => setEditando(null) : null}
        campos={[
          { name: 'texto', label: 'Evolución', multilinea: true },
          { name: 'peso', label: 'Peso (kg), obligatorio', type: 'number', step: 'any', min: '0.1', max: '700' },
        ]}
        enviar={guardar} />
      <Evoluciones key={paciente.id} ruta={`${base}/evoluciones`} version={version}
        profesionalId={sesion.id} onEditar={setEditando} />
    </>
  )
}

function SeccionLaboratorio({ base }) {
  const [datos, recargar] = useDatos(`${base}/laboratorios`)
  async function guardar(v) {
    const resultados = v.resultados.split('\n').filter((l) => l.trim()).map((l) => {
      const [parametro = '', valor = '', unidad = ''] = l.split(';').map((x) => x.trim())
      return { parametro, valor, unidad }
    })
    await api.post(`${base}/laboratorios`, { nombre: v.nombre, resultados })
    recargar()
  }
  return (
    <>
      <Formulario titulo="Nuevo análisis"
        campos={[
          { name: 'nombre', label: 'Estudio' },
          { name: 'resultados', label: 'Resultados, uno por línea: parámetro; valor; unidad', multilinea: true, placeholder: 'Hemoglobina; 13.5; g/dL' },
        ]}
        enviar={guardar} />
      {datos && <Laboratorios items={datos} />}
    </>
  )
}

function SeccionImagenes({ base }) {
  const [datos, recargar] = useDatos(`${base}/imagenes`)
  async function guardar(v, form) {
    const cuerpo = new FormData(form)
    await api.post(`${base}/imagenes`, cuerpo)
    recargar()
  }
  return (
    <>
      <Formulario titulo="Nueva imagen"
        campos={[
          { name: 'descripcion', label: 'Descripción' },
          { name: 'archivo', label: 'Archivo (PNG o JPEG, hasta 5 MB)', type: 'file', accept: 'image/png,image/jpeg' },
        ]}
        enviar={guardar} />
      {datos && <Imagenes items={datos} urlDe={(id) => `/api${base}/imagenes/${id}/archivo`} />}
    </>
  )
}

function SeccionRestricciones({ base, paciente, onCambio }) {
  return (
    <>
      <Formulario titulo="Nueva restricción"
        campos={[
          { name: 'tipo', label: 'Tipo', placeholder: 'Alergia, contraindicación de vacuna...' },
          { name: 'descripcion', label: 'Descripción', multilinea: true },
        ]}
        enviar={async (v) => onCambio(await api.post(`${base}/restricciones`, v))} />
      {paciente.restricciones.map((r, i) => (
        <div className="card" key={i}>
          <strong>{r.tipo}</strong>: {r.descripcion}
          <div className="meta">{fecha(r.fecha)} · Cargó: {r.profesional}</div>
        </div>
      ))}
    </>
  )
}

function SeccionPrescripciones({ base }) {
  const [datos, recargar] = useDatos(`${base}/prescripciones`)
  async function guardar(v) {
    await api.post(`${base}/prescripciones`, { ...v, dosis: Number(v.dosis) })
    recargar()
  }
  return (
    <>
      <Formulario titulo="Nueva prescripción"
        campos={[
          { name: 'medicamento', label: 'Medicamento' },
          { name: 'dosis', label: 'Dosis', type: 'number', step: 'any', min: '0' },
          { name: 'unidad', label: 'Unidad', placeholder: 'mg' },
          { name: 'frecuencia', label: 'Frecuencia', placeholder: 'cada 8 horas' },
          { name: 'indicacion', label: 'Indicación', multilinea: true },
        ]}
        enviar={guardar} />
      {datos?.map((p) => (
        <div className="card" key={p.id}>
          <strong>{p.medicamento}</strong> {p.dosis} {p.unidad}, {p.frecuencia}
          <p>{p.indicacion}</p>
          <div className="meta">{fecha(p.fecha)} · Cargó: {p.profesional}</div>
        </div>
      ))}
    </>
  )
}

function Internados() {
  const [internados, recargar] = useDatos('/internados')
  const [ultimos, setUltimos] = useState({})

  useEffect(() => {
    const fuente = new EventSource('/api/internados/stream')
    fuente.onmessage = (e) => {
      if (!e.data.startsWith('{')) return
      const medicion = JSON.parse(e.data)
      setUltimos((prev) => ({ ...prev, [medicion.pacienteId]: medicion }))
    }
    return () => fuente.close()
  }, [])

  if (!internados) return null
  return (
    <>
      <h2>Pacientes internados</h2>
      {internados.length === 0 && <p className="meta">No hay pacientes internados.</p>}
      {internados.map((p) => (
        <Internado key={p.id} paciente={p} medicion={ultimos[p.id] ?? p.ultimo} onGuardado={recargar} />
      ))}
    </>
  )
}

function Internado({ paciente, medicion, onGuardado }) {
  const [abierto, setAbierto] = useState(false)
  async function guardar(v) {
    const cuerpo = Object.fromEntries(Object.entries(v).map(([k, x]) => [k, Number(x)]))
    await api.post(`/pacientes/${paciente.id}/signos`, cuerpo)
    onGuardado()
  }
  return (
    <div className="card">
      <div className="fila">
        <strong>{paciente.nombre}</strong><span className="meta">DNI {paciente.dni}</span>
        <button style={{ marginLeft: 'auto' }} onClick={() => setAbierto(!abierto)}>{abierto ? 'Cerrar' : 'Cargar medición'}</button>
      </div>
      {medicion ? (
        <>
          <div className="signos">
            <div><b>{medicion.frecuenciaCardiaca}</b>FC (lpm)</div>
            <div><b>{medicion.presionSistolica}/{medicion.presionDiastolica}</b>Presión (mmHg)</div>
            <div><b>{medicion.saturacion}%</b>SpO₂</div>
            <div><b>{medicion.temperatura}°</b>Temperatura</div>
          </div>
          <div className="meta">Última medición: {fecha(medicion.fecha)}</div>
        </>
      ) : <p className="meta">Sin mediciones todavía.</p>}
      {abierto && (
        <Formulario titulo="Nueva medición"
          campos={[
            { name: 'frecuenciaCardiaca', label: 'Frecuencia cardíaca (lpm)', type: 'number' },
            { name: 'presionSistolica', label: 'Presión sistólica', type: 'number' },
            { name: 'presionDiastolica', label: 'Presión diastólica', type: 'number' },
            { name: 'saturacion', label: 'Saturación (%)', type: 'number' },
            { name: 'temperatura', label: 'Temperatura (°C)', type: 'number', step: '0.1' },
          ]}
          enviar={guardar} />
      )}
    </div>
  )
}
