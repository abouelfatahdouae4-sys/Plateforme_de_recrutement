import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, dateFr } from '../api'
import { Chargement, Message, Score, StatutBadge, Vide } from '../components/ui'

export default function MesCandidatures() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get('/api/candidatures/mes-candidatures').then(setListe).catch((e) => { setErreur(e.message); setListe([]) })
  }, [])

  return (
    <>
      <h1>Mes candidatures</h1>
      <Message erreur={erreur} />
      {liste === null ? <Chargement /> : liste.length === 0 ? <Vide>Vous n'avez pas encore postulé. <Link to="/">Voir les offres</Link></Vide> : (
        <table className="tableau">
          <thead><tr><th>Offre</th><th>Association</th><th>Date</th><th>Mode</th><th>Domaine (IA)</th><th>Compatibilité</th><th>Statut</th></tr></thead>
          <tbody>
            {liste.map((c) => (
              <tr key={c.id}>
                <td>{c.offreId ? <Link to={`/offres/${c.offreId}`}>{c.offreTitre}</Link> : <em>{c.offreTitre}</em>}</td>
                <td><Link to={`/associations/${c.associationId}`}>{c.associationNom}</Link></td>
                <td>{dateFr(c.dateCandidature)}</td>
                <td>{c.viaCV ? 'CV' : 'Formulaire'}</td>
                <td>{c.categorie || <span className="muted">—</span>}</td>
                <td>{c.spontanee ? <span className="muted small">Demande spontanée</span> : <Score valeur={c.scoreMatching} analyse={c.analyseTerminee} />}</td>
                <td><StatutBadge statut={c.statut} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <p className="muted small">Une fois une candidature acceptée, vous pouvez donner votre avis sur l'association depuis sa page.</p>
    </>
  )
}
