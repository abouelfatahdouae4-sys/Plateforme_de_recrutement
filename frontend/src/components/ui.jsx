import { STATUTS, TYPES } from '../api'

export function TypeBadge({ type }) {
  return <span className={`badge ${type === 'CONTRAT' ? 'badge-contrat' : 'badge-benevole'}`}>{TYPES[type] || type}</span>
}

export function StatutBadge({ statut }) {
  const cls = { EN_ATTENTE: 'badge-attente', ACCEPTEE: 'badge-ok', REFUSEE: 'badge-ko' }[statut]
  return <span className={`badge ${cls}`}>{STATUTS[statut] || statut}</span>
}

export function Score({ valeur, analyse = true }) {
  if (!analyse) return <span className="muted small">Analyse IA en cours…</span>
  if (valeur === null || valeur === undefined) return <span className="muted small">—</span>
  const couleur = valeur >= 60 ? 'var(--ok)' : valeur >= 35 ? 'var(--warn)' : 'var(--ko)'
  return (
    <div className="score" title="Score de compatibilité calculé par l'IA">
      <div className="score-bar"><div style={{ width: `${Math.min(100, valeur)}%`, background: couleur }} /></div>
      <span>{Math.round(valeur)} %</span>
    </div>
  )
}

export function Etoiles({ note }) {
  return <span className="etoiles" aria-label={`${note} sur 5`}>{'★'.repeat(note)}<span className="muted">{'★'.repeat(5 - note)}</span></span>
}

export function Message({ erreur, succes }) {
  if (erreur) return <div className="alerte alerte-ko">{erreur}</div>
  if (succes) return <div className="alerte alerte-ok">{succes}</div>
  return null
}

export function Vide({ children }) {
  return <div className="vide">{children}</div>
}

export function Chargement() {
  return <div className="vide">Chargement…</div>
}
