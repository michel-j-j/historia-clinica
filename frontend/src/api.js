async function pedir(ruta, opciones = {}) {
  const esForm = opciones.body instanceof FormData
  const res = await fetch('/api' + ruta, {
    ...opciones,
    headers: opciones.body && !esForm ? { 'Content-Type': 'application/json' } : {},
    body: opciones.body && !esForm ? JSON.stringify(opciones.body) : opciones.body,
  })
  if (!res.ok) {
    const problema = await res.json().catch(() => null)
    throw new Error(problema?.detail || `Error ${res.status}`)
  }
  if (res.status === 204) return null
  return res.json()
}

export const api = {
  get: (ruta) => pedir(ruta),
  post: (ruta, body) => pedir(ruta, { method: 'POST', body }),
  put: (ruta, body) => pedir(ruta, { method: 'PUT', body }),
}

export const fecha = (iso) => new Date(iso).toLocaleString('es-AR')
