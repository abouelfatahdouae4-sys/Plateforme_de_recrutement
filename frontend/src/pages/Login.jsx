import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth'
import { Message } from '../components/ui'

const ACCUEIL = { COLLABORATEUR: '/', ASSOCIATION: '/espace-association', ADMIN: '/admin' }

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState('')

  async function soumettre(e) {
    e.preventDefault()
    setErreur('')
    try {
      const u = await login(email, motDePasse)
      navigate(ACCUEIL[u.role] || '/')
    } catch (err) {
      setErreur(err.message)
    }
  }

  return (
    <div className="carte carte-etroite">
      <h1>Connexion</h1>
      <form onSubmit={soumettre} className="form">
        <label>E-mail<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required /></label>
        <label>Mot de passe<input type="password" value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} required /></label>
        <Message erreur={erreur} />
        <button className="btn btn-primary">Se connecter</button>
      </form>
      <p className="muted small">Pas encore de compte ? <Link to="/inscription">Inscrivez-vous</Link></p>
    </div>
  )
}
