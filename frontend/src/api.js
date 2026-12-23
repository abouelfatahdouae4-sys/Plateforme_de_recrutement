// Petit client HTTP : ajoute le jeton JWT et transforme les erreurs en messages lisibles.
const BASE = import.meta.env.VITE_API_URL || ''

export function getToken() {
  try { return localStorage.getItem('token') } catch { return null }
}

async function requete(methode, chemin, corps, options = {}) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  let body
  if (corps instanceof FormData) body = corps
  else if (corps !== undefined) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(corps)
  }
  const rep = await fetch(BASE + chemin, { method: methode, headers, body })
  if (!rep.ok) {
    let message = `Erreur ${rep.status}`
    try {
      const data = await rep.json()
      message = data.message || data.detail || data.error || message
    } catch { /* corps vide */ }
    if (rep.status === 401) message = 'Session expirée ou connexion requise'
    if (rep.status === 503) message = 'Service momentanément indisponible, réessayez dans un instant'
    throw new Error(message)
  }
  if (options.blob) return rep.blob()
  const texte = await rep.text()
  return texte ? JSON.parse(texte) : null
}

export const api = {
  get: (c, o) => requete('GET', c, undefined, o),
  post: (c, b) => requete('POST', c, b),
  put: (c, b) => requete('PUT', c, b),
}

export const TYPES = { BENEVOLE: 'Bénévolat', CONTRAT: 'Contrat' }
export const STATUTS = { EN_ATTENTE: 'En attente', ACCEPTEE: 'Acceptée', REFUSEE: 'Refusée' }

export function dateFr(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleDateString('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' })
}
