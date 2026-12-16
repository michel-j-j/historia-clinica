import { useCallback, useEffect, useState } from 'react'
import { api, fecha } from '../api'

export function useDatos(ruta) {
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')
  const recargar = useCallback(
    () => api.get(ruta).then((d) => { setDatos(d); setError('') }).catch((e) => setError(e.message)),
    [ruta],
  )
  useEffect(() => { recargar() }, [recargar])
  return [datos, recargar, error]
}

/** Formulario genérico: muestra los campos, envía e informa éxito o falla. */
export function Formulario({ titulo, campos, boton = 'Guardar', inicial = {}, enviar, onCancelar }) {
  const vacio = Object.fromEntries(campos.map((c) => [c.name, inicial[c.name] ?? '']))
  const [valores, setValores] = useState(vacio)
  const [aviso, setAviso] = useState(null)

  async function onSubmit(e) {
    e.preventDefault()
    setAviso(null)
    try {
      await enviar(valores, e.target)
      setValores(vacio)
      e.target.reset()
      setAviso({ clase: 'ok', texto: 'Guardado correctamente.' })
    } catch (err) {
      setAviso({ clase: 'error', texto: err.message })
    }
  }

  return (
    <form className="card form" onSubmit={onSubmit}>
      <h3>{titulo}</h3>
      {campos.map(({ label, multilinea, ...c }) => (
        <label key={c.name}>{label}
          {c.type === 'file'
            ? <input {...c} required />
            : multilinea
              ? <textarea {...c} rows="4" required value={valores[c.name]}
                  onChange={(e) => setValores({ ...valores, [c.name]: e.target.value })} />
              : <input required {...c} value={valores[c.name]}
                  onChange={(e) => setValores({ ...valores, [c.name]: e.target.value })} />}
        </label>
      ))}
      <div className="fila">
        <button>{boton}</button>
        {onCancelar && <button type="button" onClick={onCancelar}>Cancelar</button>}
      </div>
      {aviso && <span className={aviso.clase}>{aviso.texto}</span>}
    </form>
  )
}

export function Evoluciones({ ruta, version = 0, onEditar, profesionalId }) {
  const [pagina, setPagina] = useState(0)
  const [datos, recargar, error] = useDatos(`${ruta}?pagina=${pagina}`)
  const [ahora, setAhora] = useState(Date.now())
  useEffect(() => { recargar() }, [version, recargar])
  useEffect(() => {
    const t = setInterval(() => setAhora(Date.now()), 10000)
    return () => clearInterval(t)
  }, [])

  if (error) return <p className="error">{error}</p>
  if (!datos) return null
  return (
    <>
      {datos.total === 0 && <p className="meta">Todavía no hay evoluciones.</p>}
      {datos.contenido.map((e) => (
        <div className="card" key={e.id}>
          <div className="meta">{fecha(e.creadaEn)} · Cargó: {e.profesional} · Peso: {e.peso} kg</div>
          <p style={{ whiteSpace: 'pre-wrap' }}>{e.texto}</p>
          {onEditar && e.profesionalId === profesionalId && (
            <button disabled={ahora > Date.parse(e.editableHasta)} onClick={() => onEditar(e)}>Editar</button>
          )}
        </div>
      ))}
      <div className="fila">
        <button disabled={pagina === 0} onClick={() => setPagina(pagina - 1)}>Anterior</button>
        <span className="meta">Página {pagina + 1} de {Math.max(datos.totalPaginas, 1)}</span>
        <button disabled={pagina + 1 >= datos.totalPaginas} onClick={() => setPagina(pagina + 1)}>Siguiente</button>
      </div>
    </>
  )
}

export function Laboratorios({ items }) {
  if (items.length === 0) return <p className="meta">Todavía no hay análisis.</p>
  return items.map((l) => (
    <div className="card" key={l.id}>
      <strong>{l.nombre}</strong>
      <div className="meta">{fecha(l.fecha)} · Cargó: {l.profesional}</div>
      <ul>{l.resultados.map((r, i) => <li key={i}>{r.parametro}: {r.valor} {r.unidad}</li>)}</ul>
    </div>
  ))
}

export function Imagenes({ items, urlDe }) {
  if (items.length === 0) return <p className="meta">Todavía no hay imágenes.</p>
  return items.map((i) => (
    <div className="card" key={i.id}>
      <strong>{i.descripcion}</strong>
      <div className="meta">{fecha(i.fecha)} · Cargó: {i.profesional}</div>
      <p><a href={urlDe(i.id)} target="_blank" rel="noreferrer">Ver imagen</a></p>
    </div>
  ))
}
