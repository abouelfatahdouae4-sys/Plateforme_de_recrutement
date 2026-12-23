import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth'
import { Message } from '../components/ui'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [f, setF] = useState({
    role: 'COLLABORATEUR', nom: '', email: '', motDePasse: '', ville: '',
    telephone: '', competences: '', experienceAns: 0, niveauEtude: '', typeSouhaite: 'BENEVOLE',
    nomAssociation: '', domaine: '', description: '',
  })
  const [erreur, setErreur] = useState('')
  const maj = (k) => (e) => setF({ ...f, [k]: e.target.value })
  const asso = f.role === 'ASSOCIATION'

  async function soumettre(e) {
    e.preventDefault()
    setErreur('')
    try {
      await register({ ...f, experienceAns: Number(f.experienceAns) || 0 })
      navigate(asso ? '/espace-association' : '/')
    } catch (err) {
      setErreur(err.message)
    }
  }

  return (
    <div className="carte carte-moyenne">
      <h1>Créer un compte</h1>
      <div className="onglets">
        <button type="button" className={!asso ? 'actif' : ''} onClick={() => setF({ ...f, role: 'COLLABORATEUR' })}>Je suis collaborateur</button>
        <button type="button" className={asso ? 'actif' : ''} onClick={() => setF({ ...f, role: 'ASSOCIATION' })}>Je représente une association</button>
      </div>
      <form onSubmit={soumettre} className="form">
        <div className="ligne">
          <label>{asso ? 'Nom du responsable' : 'Nom complet'}<input value={f.nom} onChange={maj('nom')} required /></label>
          <label>Ville<input value={f.ville} onChange={maj('ville')} /></label>
        </div>
        <div className="ligne">
          <label>E-mail<input type="email" value={f.email} onChange={maj('email')} required /></label>
          <label>Mot de passe (6 caractères min.)<input type="password" minLength="6" value={f.motDePasse} onChange={maj('motDePasse')} required /></label>
        </div>
        {asso ? (
          <>
            <div className="ligne">
              <label>Nom de l'association<input value={f.nomAssociation} onChange={maj('nomAssociation')} required /></label>
              <label>Domaine<input value={f.domaine} onChange={maj('domaine')} placeholder="ex. éducation, santé, environnement" /></label>
            </div>
            <label>Présentation<textarea rows="3" value={f.description} onChange={maj('description')} /></label>
            <p className="muted small">Votre compte sera vérifié par un administrateur avant que vous puissiez publier des offres.</p>
          </>
        ) : (
          <>
            <label>Compétences (séparées par des virgules)<input value={f.competences} onChange={maj('competences')} placeholder="ex. communication, Excel, animation" /></label>
            <div className="ligne">
              <label>Années d'expérience<input type="number" min="0" value={f.experienceAns} onChange={maj('experienceAns')} /></label>
              <label>Niveau d'études<input value={f.niveauEtude} onChange={maj('niveauEtude')} placeholder="ex. Bac+3" /></label>
            </div>
            <div className="ligne">
              <label>Téléphone<input value={f.telephone} onChange={maj('telephone')} /></label>
              <label>Je recherche
                <select value={f.typeSouhaite} onChange={maj('typeSouhaite')}>
                  <option value="BENEVOLE">Du bénévolat</option>
                  <option value="CONTRAT">Un contrat</option>
                </select>
              </label>
            </div>
          </>
        )}
        <Message erreur={erreur} />
        <button className="btn btn-primary">Créer mon compte</button>
      </form>
    </div>
  )
}
