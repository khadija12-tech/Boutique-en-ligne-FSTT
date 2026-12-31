import { createContext, useContext } from 'react'

export const AuthContext = createContext(null)

// const { utilisateur, chargement, connexion, inscription, deconnexion } = useAuth()
export const useAuth = () => useContext(AuthContext)
