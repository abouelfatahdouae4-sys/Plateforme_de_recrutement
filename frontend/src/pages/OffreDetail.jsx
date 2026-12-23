import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api, dateFr } from '../api'
import { useAuth } from '../auth'
import { Chargement, Message, TypeBadge } from '../components/ui'
import FormulaireCandidature from '../components/FormulaireCandidature'

export default function OffreDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const [offre, setOffre] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get(`/api/offres/${id}`).then(setOffre).catch((e) => setErreur(e.message))
  }, [id])

  if (erreur) return <Message erreur={erreur} />
  if (!offre) return <Chargement />

  return (
    <div className="deux-colonnes">
      <article className="carte">
        <div className="carte-haut">
          <TypeBadge type={offre.type} />
          {!offre.estOuverte && <span className="badge badge-ko">Clôturée</span>}
        </div>
        <h1>{offre.titre}</h1>
        <p className="muted">
          <Link to={`/associations/${offre.associationId}`}>{offre.associationNom}</Link>
          {offre.ville && ` · ${offre.ville}`}{offre.domaine && ` · ${offre.domaine}`}
        </p>
        <dl className="infos">
          <div><dt>Publiée le</dt><dd>{dateFr(offre.datePublication)}</dd></div>
          {offre.dateDebut && <div><dt>Début</dt><dd>{dateFr(offre.dateDebut)}</dd></div>}
          {offre.dureeMois && <div><dt>Durée</dt><dd>{offre.dureeMois} mois</dd></div>}
        </dl>
        <h3>Description</h3>
        <p className="pre">{offre.description}</p>
        {offre.competencesRequises && (
          <>
            <h3>Compétences recherchées</h3>
            <div className="tags">{offre.competencesRequises.split(',').map((c) => <span key={c} className="tag">{c.trim()}</span>)}</div>
          </>
        )}
      </article>
      <aside className="carte">
        <h2>Postuler</h2>
        {!offre.estOuverte ? <p className="muted">Cette offre n'accepte plus de candidatures.</p>
          : !user ? <p><Link to="/connexion">Connectez-vous</Link> ou <Link to="/inscription">créez un compte collaborateur</Link> pour postuler.</p>
          : user.role !== 'COLLABORATEUR' ? <p className="muted">Seuls les collaborateurs peuvent postuler.</p>
          : <FormulaireCandidature offreId={offre.id} />}
      </aside>
    </div>
  )
}
