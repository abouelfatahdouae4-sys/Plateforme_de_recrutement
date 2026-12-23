import { NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { useAuth } from './auth'
import Offres from './pages/Offres'
import OffreDetail from './pages/OffreDetail'
import Login from './pages/Login'
import Register from './pages/Register'
import MesCandidatures from './pages/MesCandidatures'
import Profil from './pages/Profil'
import EspaceAssociation from './pages/EspaceAssociation'
import Classement from './pages/Classement'
import AssociationPage from './pages/AssociationPage'
import Admin from './pages/Admin'

function Protege({ role, children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/connexion" replace />
  if (role && user.role !== role) return <Navigate to="/" replace />
  return children
}

export default function App() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const nom = user?.role === 'ASSOCIATION' ? (user.nomAssociation || user.nom) : user?.nom

  return (
    <>
      <header className="nav">
        <div className="nav-inner">
          <NavLink to="/" className="logo"><span className="logo-mark">✓</span>RecrutAsso</NavLink>
          <nav>
            <NavLink to="/" end>Offres</NavLink>
            <NavLink to="/classement">Classement</NavLink>
            {user?.role === 'COLLABORATEUR' && <NavLink to="/mes-candidatures">Mes candidatures</NavLink>}
            {user?.role === 'ASSOCIATION' && <NavLink to="/espace-association">Espace association</NavLink>}
            {user?.role === 'ADMIN' && <NavLink to="/admin">Administration</NavLink>}
          </nav>
          <div className="nav-user">
            {user ? (
              <>
                <NavLink to="/profil" className="nav-nom">{nom}</NavLink>
                <button className="btn btn-ghost" onClick={() => { logout(); navigate('/') }}>Déconnexion</button>
              </>
            ) : (
              <>
                <NavLink to="/connexion">Connexion</NavLink>
                <NavLink to="/inscription" className="btn btn-primary">S'inscrire</NavLink>
              </>
            )}
          </div>
        </div>
      </header>
      <main className="page">
        <Routes>
          <Route path="/" element={<Offres />} />
          <Route path="/offres/:id" element={<OffreDetail />} />
          <Route path="/classement" element={<Classement />} />
          <Route path="/associations/:id" element={<AssociationPage />} />
          <Route path="/connexion" element={<Login />} />
          <Route path="/inscription" element={<Register />} />
          <Route path="/profil" element={<Protege><Profil /></Protege>} />
          <Route path="/mes-candidatures" element={<Protege role="COLLABORATEUR"><MesCandidatures /></Protege>} />
          <Route path="/espace-association" element={<Protege role="ASSOCIATION"><EspaceAssociation /></Protege>} />
          <Route path="/admin" element={<Protege role="ADMIN"><Admin /></Protege>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer className="footer">PFA EMSI · Plateforme intelligente de recrutement · Microservices + IA</footer>
    </>
  )
}
