import { useEffect, useState } from 'react'
import { useAuth } from '../auth'
import { api } from '../api'
import { Message } from '../components/ui'

export default function Profil() {
  const { user, refresh } = useAuth()
  const [f, setF] = useState(user || {})
  const [etat, setEtat] = useState({})

  useEffect(() => { refresh().then(setF).catch(() => {}) }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const maj = (k) => (e) => setF({ ...f, [k]: e.target.value })
  const collab = user?.role === 'COLLABORATEUR'
  const asso = user?.role === 'ASSOCIATION'

  async function enregistrer(e) {
    e.preventDefault()
    setEtat({})
    try {
      await api.put('/api/users/me', { ...f, experienceAns: Number(f.experienceAns) || 0 })
      setF(await refresh())
      setEtat({ succes: 'Profil enregistré' })
    } catch (err) {
      setEtat({ erreur: err.message })
    }
  }

  return (
    <div className="carte carte-moyenne">
      <h1>Mon profil</h1>
      {collab && (
        <div className="encart-ia">
          <strong>Profil calculé par l'IA</strong>
          <p>Domaine : {f.categorieIA || 'pas encore analysé (postulez avec votre CV)'}
            {f.segment !== null && f.segment !== undefined && <> · Segment n° {f.segment}</>}</p>
        </div>
      )}
      {asso && (
        <div className={`alerte ${f.estValidee ? 'alerte-ok' : 'alerte-attente'}`}>
          {f.estValidee ? 'Association validée par l\'administrateur.' : 'En attente de validation par l\'administrateur. Reconnectez-vous après validation pour publier.'}
          {f.score !== null && f.score !== undefined && f.nbAvis > 0 && <> · Score de classement : {f.score} / 100 ({f.nbAvis} avis)</>}
        </div>
      )}
      <form className="form" onSubmit={enregistrer}>
        <div className="ligne">
          <label>Nom<input value={f.nom || ''} onChange={maj('nom')} /></label>
          <label>E-mail<input value={f.email || ''} disabled /></label>
        </div>
        {collab && (
          <>
            <label>Compétences<input value={f.competences || ''} onChange={maj('competences')} /></label>
            <div className="ligne">
              <label>Années d'expérience<input type="number" min="0" value={f.experienceAns ?? 0} onChange={maj('experienceAns')} /></label>
              <label>Niveau d'études<input value={f.niveauEtude || ''} onChange={maj('niveauEtude')} /></label>
            </div>
            <div className="ligne">
              <label>Ville<input value={f.ville || ''} onChange={maj('ville')} /></label>
              <label>Téléphone<input value={f.telephone || ''} onChange={maj('telephone')} /></label>
            </div>
          </>
        )}
        {asso && (
          <>
            <div className="ligne">
              <label>Nom de l'association<input value={f.nomAssociation || ''} onChange={maj('nomAssociation')} /></label>
              <label>Domaine<input value={f.domaine || ''} onChange={maj('domaine')} /></label>
            </div>
            <label>Ville<input value={f.ville || ''} onChange={maj('ville')} /></label>
            <label>Présentation<textarea rows="4" value={f.description || ''} onChange={maj('description')} /></label>
          </>
        )}
        <Message {...etat} />
        {user?.role !== 'ADMIN' && <button className="btn btn-primary">Enregistrer</button>}
      </form>
    </div>
  )
}
