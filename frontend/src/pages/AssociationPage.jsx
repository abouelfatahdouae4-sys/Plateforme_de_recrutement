import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api, dateFr } from '../api'
import { useAuth } from '../auth'
import { Chargement, Etoiles, Message, TypeBadge, Vide } from '../components/ui'
import FormulaireCandidature from '../components/FormulaireCandidature'

const SENTIMENTS = { positif: 'badge-ok', neutre: 'badge-attente', negatif: 'badge-ko' }

export default function AssociationPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const [asso, setAsso] = useState(null)
  const [avis, setAvis] = useState([])
  const [offres, setOffres] = useState([])
  const [erreur, setErreur] = useState('')
  const [spontanee, setSpontanee] = useState(false)

  const chargerAvis = () => api.get(`/api/reviews/association/${id}`).then(setAvis).catch(() => setAvis([]))

  useEffect(() => {
    api.get(`/api/users/associations/${id}`).then(setAsso).catch((e) => setErreur(e.message))
    api.get('/api/offres').then((l) => setOffres(l.filter((o) => String(o.associationId) === id))).catch(() => {})
    chargerAvis()
  }, [id]) // eslint-disable-line react-hooks/exhaustive-deps

  async function signaler(reviewId) {
    try { await api.put(`/api/reviews/${reviewId}/signaler`); chargerAvis() } catch (e) { setErreur(e.message) }
  }

  if (erreur && !asso) return <Message erreur={erreur} />
  if (!asso) return <Chargement />
  const collab = user?.role === 'COLLABORATEUR'

  return (
    <div className="deux-colonnes">
      <div>
        <div className="carte">
          <h1>{asso.nomAssociation}</h1>
          <p className="muted">{[asso.domaine, asso.ville].filter(Boolean).join(' · ')}</p>
          {asso.nbAvis > 0 && <p>Score de classement : <strong>{asso.score} / 100</strong> ({asso.nbAvis} avis)</p>}
          {asso.description && <p className="pre">{asso.description}</p>}
        </div>
        <h2>Offres ouvertes</h2>
        {offres.length === 0 ? <Vide>Aucune offre ouverte.</Vide> : offres.map((o) => (
          <Link to={`/offres/${o.id}`} key={o.id} className="carte carte-lien carte-compacte">
            <TypeBadge type={o.type} /> <strong>{o.titre}</strong> <span className="muted small">{o.ville}</span>
          </Link>
        ))}
        <h2>Avis ({avis.length})</h2>
        <Message erreur={erreur} />
        {avis.length === 0 ? <Vide>Pas encore d'avis.</Vide> : avis.map((a) => (
          <div className="carte avis" key={a.id}>
            <div className="carte-haut">
              <span><Etoiles note={a.note} /> <strong>{a.collaborateurNom}</strong></span>
              <span className="muted small">{dateFr(a.dateAvis)}</span>
            </div>
            {a.commentaire && <p>{a.commentaire}</p>}
            <div className="carte-haut">
              {a.sentiment ? <span className={`badge ${SENTIMENTS[a.sentiment]}`}>Sentiment IA : {a.sentiment}</span> : <span className="muted small">Analyse en cours…</span>}
              {user && !a.signale && <button className="lien-discret" onClick={() => signaler(a.id)}>Signaler</button>}
              {a.signale && <span className="muted small">Signalé</span>}
            </div>
          </div>
        ))}
      </div>
      <aside>
        {collab && <FormulaireAvis associationId={asso.id} onPublie={chargerAvis} />}
        {collab && (
          <div className="carte">
            <h2>Demande spontanée</h2>
            {spontanee ? <FormulaireCandidature associationId={asso.id} /> : (
              <>
                <p className="muted small">Aucune offre ne vous correspond ? Proposez directement votre profil à cette association.</p>
                <button className="btn btn-ghost" onClick={() => setSpontanee(true)}>Envoyer une demande spontanée</button>
              </>
            )}
          </div>
        )}
        {!user && <div className="carte"><p><Link to="/connexion">Connectez-vous</Link> pour donner un avis ou envoyer une demande spontanée.</p></div>}
      </aside>
    </div>
  )
}

function FormulaireAvis({ associationId, onPublie }) {
  const [note, setNote] = useState(5)
  const [commentaire, setCommentaire] = useState('')
  const [etat, setEtat] = useState({})

  async function publier(e) {
    e.preventDefault()
    setEtat({})
    try {
      await api.post('/api/reviews', { associationId, note: Number(note), commentaire })
      setEtat({ succes: 'Merci ! Votre avis est publié ; le classement sera mis à jour après l\'analyse IA.' })
      setCommentaire('')
      onPublie()
    } catch (err) { setEtat({ erreur: err.message }) }
  }

  return (
    <form className="carte form" onSubmit={publier}>
      <h2>Donner mon avis</h2>
      <label>Note
        <select value={note} onChange={(e) => setNote(e.target.value)}>
          {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{'★'.repeat(n)} ({n}/5)</option>)}
        </select>
      </label>
      <label>Commentaire<textarea rows="4" value={commentaire} onChange={(e) => setCommentaire(e.target.value)} maxLength="2000" /></label>
      <Message {...etat} />
      <button className="btn btn-primary">Publier</button>
      <p className="muted small">Réservé aux collaborateurs dont une candidature a été acceptée par cette association.</p>
    </form>
  )
}
