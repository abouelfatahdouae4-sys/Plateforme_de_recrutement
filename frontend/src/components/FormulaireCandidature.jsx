import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../auth'
import { Message } from './ui'

/** Candidature à une offre (offreId) ou demande spontanée à une association (associationId). */
export default function FormulaireCandidature({ offreId, associationId }) {
  const { user } = useAuth()
  const [mode, setMode] = useState('cv')
  const [message, setMessage] = useState('')
  const [competences, setCompetences] = useState(user?.competences || '')
  const [experience, setExperience] = useState(user?.experienceAns ?? 0)
  const [fichier, setFichier] = useState(null)
  const [etat, setEtat] = useState({})
  const [envoi, setEnvoi] = useState(false)

  async function envoyer(e) {
    e.preventDefault()
    setEtat({})
    setEnvoi(true)
    try {
      if (mode === 'cv') {
        if (!fichier) throw new Error('Choisissez votre CV au format PDF')
        const data = new FormData()
        data.append('file', fichier)
        if (offreId) data.append('offreId', offreId)
        if (associationId) data.append('associationId', associationId)
        if (message) data.append('message', message)
        await api.post('/api/candidatures/cv', data)
      } else {
        await api.post('/api/candidatures/formulaire', {
          offreId, associationId, message, competences, experienceAns: Number(experience) || 0,
        })
      }
      setEtat({ succes: 'ok' })
    } catch (err) {
      setEtat({ erreur: err.message })
    } finally {
      setEnvoi(false)
    }
  }

  if (etat.succes) {
    return (
      <div className="alerte alerte-ok">
        Candidature envoyée ! L'IA analyse votre profil.{' '}
        <Link to="/mes-candidatures">Suivre mes candidatures</Link>
      </div>
    )
  }

  return (
    <form onSubmit={envoyer} className="form">
      <div className="onglets">
        <button type="button" className={mode === 'cv' ? 'actif' : ''} onClick={() => setMode('cv')}>Déposer mon CV</button>
        <button type="button" className={mode === 'form' ? 'actif' : ''} onClick={() => setMode('form')}>Remplir le formulaire</button>
      </div>
      {mode === 'cv' ? (
        <label>CV (PDF, 5 Mo max)
          <input type="file" accept="application/pdf,.pdf" onChange={(e) => setFichier(e.target.files[0])} />
        </label>
      ) : (
        <>
          <label>Compétences (séparées par des virgules)
            <input value={competences} onChange={(e) => setCompetences(e.target.value)} placeholder="ex. animation, soutien scolaire, anglais" required />
          </label>
          <label>Années d'expérience
            <input type="number" min="0" max="50" value={experience} onChange={(e) => setExperience(e.target.value)} />
          </label>
        </>
      )}
      <label>Message de motivation
        <textarea rows="4" value={message} onChange={(e) => setMessage(e.target.value)} placeholder="Pourquoi cette mission vous intéresse…" />
      </label>
      <Message erreur={etat.erreur} />
      <button className="btn btn-primary" disabled={envoi}>{envoi ? 'Envoi…' : 'Envoyer ma candidature'}</button>
    </form>
  )
}
