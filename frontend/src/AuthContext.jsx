import { createContext, useContext, useState } from 'react'
import { api, setCredentials, clearCredentials } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  async function login(username, password) {
    setCredentials(username, password)
    try {
      setUser(await api('/me'))
    } catch (e) {
      clearCredentials()
      throw e
    }
  }

  function logout() {
    clearCredentials()
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)