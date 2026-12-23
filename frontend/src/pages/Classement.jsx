import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { Chargement, Message, Vide } from '../components/ui'

export default function Classement() {
  const [lignes, setLignes] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get('/api/reviews/classement').then(setLignes).catch((e) => { setErreur(e.message); setLignes([]) })
  }, [])

  return (
    <>
      <h1>Classement des associations</h1>
      <p className="muted">
        Le score (sur 100) combine la note moyenne, corrigée selon le nombre d'avis (moyenne bayésienne, 70 %),
        et le sentiment des commentaires analysé par l'IA (30 %).
      </p>
      <Message erreur={erreur} />
      {lignes === null ? <Chargement /> : lignes.length === 0 ? <Vide>Aucune association validée pour le moment.</Vide> : (
        <table className="tableau">
          <thead><tr><th>Rang</th><th>Association</th><th>Domaine</th><th>Ville</th><th>Note moyenne</th><th>Score</th></tr></thead>
          <tbody>
            {lignes.map((l) => (
              <tr key={l.associationId}>
                <td className="rang">{l.nbAvis > 0 ? l.rang : '—'}</td>
                <td><Link to={`/associations/${l.associationId}`}>{l.nomAssociation}</Link></td>
                <td>{l.domaine}</td>
                <td>{l.ville}</td>
                <td>{l.nbAvis > 0 ? `${l.moyenne.toFixed(1)} / 5` : '—'}</td>
                <td><strong>{l.nbAvis > 0 ? l.score.toFixed(1) : '—'}</strong></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
