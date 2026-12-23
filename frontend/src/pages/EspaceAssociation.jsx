import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, dateFr } from '../api'
import { useAuth } from '../auth'
import { Chargement, Message, Score, StatutBadge, TypeBadge, Vide } from '../components/ui'

const OFFRE_VIDE = { titre: '', description: '', competencesRequises: '', type: 'BENEVOLE', ville: '', domaine: '', dateDebut: '', dureeMois: '' }

export default function EspaceAssociation() {
  const { user } = useAuth()
  const [onglet, setOnglet] = useState('candidatures')
  return (
    <>
      <h1>{user.nomAssociation || user.nom}</h1>
      {!user.estValidee && (
        <div className="alerte alerte-attente">
          Votre association est en attente de validation. Vous pourrez publier des offres une fois validée (reconnectez-vous ensuite).
        </div>
      )}
      <div className="onglets">
        <button className={onglet === 'candidatures' ? 'actif' : ''} onClick={() => setOnglet('candidatures')}>Candidatures reçues</button>
        <button className={onglet === 'offres' ? 'actif' : ''} onClick={() => setOnglet('offres')}>Mes offres</button>
      </div>
      {onglet === 'candidatures' ? <Candidatures /> : <MesOffres />}
    </>
  )
}

function Candidatures() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')
  const [filtre, setFiltre] = useState('TOUTES')

  const charger = () => api.get('/api/candidatures/recues').then(setListe).catch((e) => { setErreur(e.message); setListe([]) })
  useEffect(() => { charger() }, [])

  async function statut(id, s) {
    try {
      await api.put(`/api/candidatures/${id}/statut?statut=${s}`)
      charger()
    } catch (e) { setErreur(e.message) }
  }

  async function voirCV(id) {
    try {
      const blob = await api.get(`/api/candidatures/${id}/cv`, { blob: true })
      window.open(URL.createObjectURL(blob), '_blank')
    } catch (e) { setErreur(e.message) }
  }

  if (liste === null) return <Chargement />
  const affichees = liste.filter((c) => filtre === 'TOUTES' || c.statut === filtre)
  return (
    <>
      <Message erreur={erreur} />
      <div className="barre">
        <p className="muted small">Classées par score de compatibilité calculé par l'IA (les plus pertinentes en premier).</p>
        <select value={filtre} onChange={(e) => setFiltre(e.target.value)}>
          <option value="TOUTES">Toutes</option>
          <option value="EN_ATTENTE">En attente</option>
          <option value="ACCEPTEE">Acceptées</option>
          <option value="REFUSEE">Refusées</option>
        </select>
      </div>
      {affichees.length === 0 ? <Vide>Aucune candidature pour le moment.</Vide> : (
        <div className="liste">
          {affichees.map((c) => (
            <div className="carte candidature" key={c.id}>
              <div className="candidature-tete">
                <div>
                  <h3>{c.collaborateurNom}</h3>
                  <p className="muted small">{c.collaborateurEmail} · {dateFr(c.dateCandidature)} · {c.viaCV ? 'CV déposé' : 'Formulaire'}</p>
                  <p className="small">Pour : <strong>{c.offreTitre}</strong></p>
                </div>
                <div className="candidature-score">
                  {c.spontanee ? <span className="badge">Spontanée</span> : <Score valeur={c.scoreMatching} analyse={c.analyseTerminee} />}
                  <StatutBadge statut={c.statut} />
                </div>
              </div>
              {c.categorie && <p className="small">Domaine détecté par l'IA : <strong>{c.categorie}</strong></p>}
              {c.competences && <div className="tags">{c.competences.split(',').filter(Boolean).map((x) => <span className="tag" key={x}>{x.trim()}</span>)}</div>}
              {c.experienceAns !== null && c.experienceAns !== undefined && <p className="small muted">{c.experienceAns} an(s) d'expérience</p>}
              {c.message && <p className="citation">{c.message}</p>}
              <div className="actions">
                {c.viaCV && <button className="btn btn-ghost" onClick={() => voirCV(c.id)}>Voir le CV</button>}
                {c.statut !== 'ACCEPTEE' && <button className="btn btn-ok" onClick={() => statut(c.id, 'ACCEPTEE')}>Accepter</button>}
                {c.statut !== 'REFUSEE' && <button className="btn btn-ko" onClick={() => statut(c.id, 'REFUSEE')}>Refuser</button>}
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  )
}

function MesOffres() {
  const [offres, setOffres] = useState(null)
  const [edition, setEdition] = useState(null)
  const [etat, setEtat] = useState({})

  const charger = () => api.get('/api/offres/mes-offres').then(setOffres).catch((e) => { setEtat({ erreur: e.message }); setOffres([]) })
  useEffect(() => { charger() }, [])

  async function enregistrer(e) {
    e.preventDefault()
    setEtat({})
    const corps = { ...edition, dureeMois: edition.dureeMois ? Number(edition.dureeMois) : null, dateDebut: edition.dateDebut || null }
    try {
      if (edition.id) await api.put(`/api/offres/${edition.id}`, corps)
      else await api.post('/api/offres', corps)
      setEdition(null)
      setEtat({ succes: 'Offre enregistrée' })
      charger()
    } catch (err) { setEtat({ erreur: err.message }) }
  }

  async function cloturer(id) {
    try { await api.put(`/api/offres/${id}/cloturer`); charger() } catch (e) { setEtat({ erreur: e.message }) }
  }

  const maj = (k) => (e) => setEdition({ ...edition, [k]: e.target.value })

  if (edition) {
    return (
      <form className="carte form" onSubmit={enregistrer}>
        <h2>{edition.id ? 'Modifier l\'offre' : 'Nouvelle offre'}</h2>
        <label>Titre<input value={edition.titre} onChange={maj('titre')} required /></label>
        <div className="ligne">
          <label>Type
            <select value={edition.type} onChange={maj('type')}>
              <option value="BENEVOLE">Bénévolat</option>
              <option value="CONTRAT">Contrat</option>
            </select>
          </label>
          <label>Domaine<input value={edition.domaine || ''} onChange={maj('domaine')} /></label>
        </div>
        <div className="ligne">
          <label>Ville<input value={edition.ville || ''} onChange={maj('ville')} /></label>
          <label>Date de début<input type="date" value={edition.dateDebut || ''} onChange={maj('dateDebut')} /></label>
          <label>Durée (mois)<input type="number" min="1" value={edition.dureeMois || ''} onChange={maj('dureeMois')} /></label>
        </div>
        <label>Description<textarea rows="6" value={edition.description} onChange={maj('description')} required /></label>
        <label>Compétences recherchées (séparées par des virgules)
          <input value={edition.competencesRequises || ''} onChange={maj('competencesRequises')} placeholder="ex. animation, anglais, premiers secours" />
        </label>
        <p className="muted small">Les compétences servent à l'IA pour calculer le score de compatibilité des candidats.</p>
        <Message erreur={etat.erreur} />
        <div className="actions">
          <button type="button" className="btn btn-ghost" onClick={() => setEdition(null)}>Annuler</button>
          <button className="btn btn-primary">Enregistrer</button>
        </div>
      </form>
    )
  }

  return (
    <>
      <div className="barre">
        <Message {...etat} />
        <button className="btn btn-primary" onClick={() => { setEtat({}); setEdition({ ...OFFRE_VIDE }) }}>+ Publier une offre</button>
      </div>
      {offres === null ? <Chargement /> : offres.length === 0 ? <Vide>Vous n'avez pas encore publié d'offre.</Vide> : (
        <table className="tableau">
          <thead><tr><th>Titre</th><th>Type</th><th>Ville</th><th>Publiée le</th><th>État</th><th></th></tr></thead>
          <tbody>
            {offres.map((o) => (
              <tr key={o.id}>
                <td><Link to={`/offres/${o.id}`}>{o.titre}</Link></td>
                <td><TypeBadge type={o.type} /></td>
                <td>{o.ville}</td>
                <td>{dateFr(o.datePublication)}</td>
                <td>{o.estOuverte ? <span className="badge badge-ok">Ouverte</span> : <span className="badge badge-ko">Clôturée</span>}</td>
                <td className="actions">
                  <button className="btn btn-ghost" onClick={() => setEdition({ ...o, dateDebut: o.dateDebut || '', dureeMois: o.dureeMois || '' })}>Modifier</button>
                  {o.estOuverte && <button className="btn btn-ghost" onClick={() => cloturer(o.id)}>Clôturer</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
