import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, dateFr } from '../api'
import { Chargement, Message, TypeBadge, Vide } from '../components/ui'

export default function Offres() {
  const [offres, setOffres] = useState(null)
  const [erreur, setErreur] = useState('')
  const [filtres, setFiltres] = useState({ q: '', type: '', ville: '', domaine: '' })

  async function charger(f = filtres) {
    setErreur('')
    try {
      const params = new URLSearchParams(Object.entries(f).filter(([, v]) => v))
      setOffres(await api.get(`/api/offres?${params}`))
    } catch (e) {
      setErreur(e.message)
      setOffres([])
    }
  }

  useEffect(() => { charger() }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const maj = (k) => (e) => setFiltres({ ...filtres, [k]: e.target.value })

  return (
    <>
      <section className="hero">
        <h1>Trouvez une mission qui a du sens</h1>
        <p>Bénévolat ou contrat : les associations publient leurs besoins, l'IA vous aide à trouver celles qui vous correspondent.</p>
      </section>
      <form className="filtres" onSubmit={(e) => { e.preventDefault(); charger() }}>
        <input placeholder="Mot-clé (ex. soutien scolaire, React…)" value={filtres.q} onChange={maj('q')} />
        <select value={filtres.type} onChange={maj('type')}>
          <option value="">Tous les types</option>
          <option value="BENEVOLE">Bénévolat</option>
          <option value="CONTRAT">Contrat</option>
        </select>
        <input placeholder="Ville" value={filtres.ville} onChange={maj('ville')} />
        <input placeholder="Domaine" value={filtres.domaine} onChange={maj('domaine')} />
        <button className="btn btn-primary">Rechercher</button>
      </form>
      <Message erreur={erreur} />
      {offres === null ? <Chargement /> : offres.length === 0 ? <Vide>Aucune offre ne correspond à votre recherche.</Vide> : (
        <div className="grille">
          {offres.map((o) => (
            <Link to={`/offres/${o.id}`} key={o.id} className="carte carte-lien">
              <div className="carte-haut">
                <TypeBadge type={o.type} />
                <span className="muted small">{dateFr(o.datePublication)}</span>
              </div>
              <h3>{o.titre}</h3>
              <p className="muted">{o.associationNom}{o.ville ? ` · ${o.ville}` : ''}</p>
              <p className="extrait">{o.description}</p>
              {o.competencesRequises && (
                <div className="tags">{o.competencesRequises.split(',').slice(0, 4).map((c) => <span key={c} className="tag">{c.trim()}</span>)}</div>
              )}
            </Link>
          ))}
        </div>
      )}
    </>
  )
}
