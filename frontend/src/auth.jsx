import { createContext, useContext, useState } from 'react'
import { api } from './api'

const AuthContext = createContext(null)

function lire(cle) {
  try { return JSON.parse(localStorage.getItem(cle)) } catch { return null }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => lire('user'))

  function enregistrer({ token, utilisateur }) {
    try {
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(utilisateur))
    } catch { /* stockage indisponible */ }
    setUser(utilisateur)
    return utilisateur
  }

  const valeur = {
    user,
    role: user?.role,
    login: async (email, motDePasse) => enregistrer(await api.post('/api/auth/login', { email, motDePasse })),
    register: async (data) => enregistrer(await api.post('/api/auth/register', data)),
    refresh: async () => {
      const u = await api.get('/api/users/me')
      try { localStorage.setItem('user', JSON.stringify(u)) } catch { /* ignore */ }
      setUser(u)
      return u
    },
    logout: () => {
      try { localStorage.removeItem('token'); localStorage.removeItem('user') } catch { /* ignore */ }
      setUser(null)
    },
  }
  return <AuthContext.Provider value={valeur}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
