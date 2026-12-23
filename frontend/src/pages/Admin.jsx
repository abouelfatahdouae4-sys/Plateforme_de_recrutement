import { useEffect, useState } from 'react'
import { api, dateFr } from '../api'
import { Chargement, Etoiles, Message, Vide } from '../components/ui'

export default function Admin() {
  const [onglet, setOnglet] = useState('associations')
  return (
    <>
      <h1>Administration</h1>
      <div className="onglets">
        <button className={onglet === 'associations' ? 'actif' : ''} onClick={() => setOnglet('associations')}>Associations</button>
        <button className={onglet === 'avis' ? 'actif' : ''} onClick={() => setOnglet('avis')}>Avis signalés</button>
        <button className={onglet === 'ia' ? 'actif' : ''} onClick={() => setOnglet('ia')}>Segmentation IA</button>
      </div>
      {onglet === 'associations' && <Associations />}
      {onglet === 'avis' && <AvisSignales />}
      {onglet === 'ia' && <Segmentation />}
    </>
  )
}

function Associations() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')
  const charger = () => api.get('/api/users/associations?validees=false').then(setListe).catch((e) => { setErreur(e.message); setListe([]) })
  useEffect(() => { charger() }, [])

  async function valider(id, valide) {
    try { await api.put(`/api/users/associations/${id}/valider?valide=${valide}`); charger() } catch (e) { setErreur(e.message) }
  }

  if (liste === null) return <Chargement />
  const triees = [...liste].sort((a, b) => Number(a.estValidee) - Number(b.estValidee))
  return (
    <>
      <Message erreur={erreur} />
      {triees.length === 0 ? <Vide>Aucune association inscrite.</Vide> : (
        <table className="tableau">
          <thead><tr><th>Association</th><th>Responsable</th><th>Domaine</th><th>Ville</th><th>Inscrite le</th><th>État</th><th></th></tr></thead>
          <tbody>
            {triees.map((a) => (
              <tr key={a.id}>
                <td><strong>{a.nomAssociation}</strong><div className="muted small">{a.email}</div></td>
                <td>{a.nom}</td>
                <td>{a.domaine}</td>
                <td>{a.ville}</td>
                <td>{dateFr(a.dateInscription)}</td>
                <td>{a.estValidee ? <span className="badge badge-ok">Validée</span> : <span className="badge badge-attente">En attente</span>}</td>
                <td>{a.estValidee
                  ? <button className="btn btn-ghost" onClick={() => valider(a.id, false)}>Bloquer</button>
                  : <button className="btn btn-ok" onClick={() => valider(a.id, true)}>Valider</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}

function AvisSignales() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')
  const charger = () => api.get('/api/reviews/signales').then(setListe).catch((e) => { setErreur(e.message); setListe([]) })
  useEffect(() => { charger() }, [])

  async function moderer(id, masquer) {
    try { await api.put(`/api/reviews/${id}/moderer?masquer=${masquer}`); charger() } catch (e) { setErreur(e.message) }
  }

  if (liste === null) return <Chargement />
  return (
    <>
      <Message erreur={erreur} />
      {liste.length === 0 ? <Vide>Aucun avis signalé.</Vide> : liste.map((a) => (
        <div className="carte avis" key={a.id}>
          <div className="carte-haut">
            <span><Etoiles note={a.note} /> <strong>{a.collaborateurNom}</strong> · association n° {a.associationId}</span>
            <span className="muted small">{dateFr(a.dateAvis)}</span>
          </div>
          <p>{a.commentaire}</p>
          <div className="actions">
            <button className="btn btn-ghost" onClick={() => moderer(a.id, false)}>Garder l'avis</button>
            <button className="btn btn-ko" onClick={() => moderer(a.id, true)}>Masquer l'avis</button>
          </div>
        </div>
      ))}
    </>
  )
}

function Segmentation() {
  const [resultat, setResultat] = useState(null)
  const [collabs, setCollabs] = useState([])
  const [etat, setEtat] = useState({})
  const [calcul, setCalcul] = useState(false)

  async function lancer() {
    setEtat({})
    setCalcul(true)
    try {
      const liste = await api.get('/api/users/collaborateurs')
      setCollabs(liste)
      const profils = liste.map((c) => ({ id: c.id, competences: c.competences || '', experienceAns: c.experienceAns || 0 }))
      if (profils.length === 0) throw new Error('Aucun collaborateur inscrit')
      setResultat(await api.post('/api/ai/segment', { profils }))
    } catch (e) { setEtat({ erreur: e.message }) } finally { setCalcul(false) }
  }

  async function enregistrer() {
    try {
      const segments = Object.fromEntries(resultat.segments.map((s) => [s.id, s.segment]))
      await api.put('/api/users/collaborateurs/segments', segments)
      setEtat({ succes: 'Segments enregistrés dans les profils des collaborateurs' })
    } catch (e) { setEtat({ erreur: e.message }) }
  }

  const nom = (id) => collabs.find((c) => c.id === id)?.nom || `#${id}`

  return (
    <div className="carte">
      <h2>Segmentation des collaborateurs (K-Means)</h2>
      <p className="muted small">Regroupe les collaborateurs selon leurs compétences et leur expérience. Le nombre de groupes est choisi automatiquement avec le score de silhouette.</p>
      <button className="btn btn-primary" onClick={lancer} disabled={calcul}>{calcul ? 'Calcul…' : 'Lancer la segmentation'}</button>
      <Message {...etat} />
      {resultat && (
        <>
          <p>{resultat.k} segment(s){resultat.silhouette !== null && <> · silhouette = {resultat.silhouette}</>}</p>
          <div className="grille">
            {Object.entries(resultat.descriptions).map(([i, desc]) => (
              <div className="carte" key={i}>
                <h3>Segment {i}</h3>
                <p className="muted small">{desc}</p>
                <ul>{resultat.segments.filter((s) => String(s.segment) === i).map((s) => <li key={s.id}>{nom(s.id)}</li>)}</ul>
              </div>
            ))}
          </div>
          <button className="btn btn-ok" onClick={enregistrer}>Enregistrer les segments</button>
        </>
      )}
    </div>
  )
}
