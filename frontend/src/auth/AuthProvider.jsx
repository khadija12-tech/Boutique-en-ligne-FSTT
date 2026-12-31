import { useEffect, useState } from 'react'
import { api, enregistrerToken, lireToken, supprimerToken } from '../api/client'
import { AuthContext } from './AuthContext'

export default function AuthProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(null)
  const [chargement, setChargement] = useState(() => lireToken() !== null)

  // Après un rechargement de page, on retrouve l'utilisateur à partir du jeton enregistré.
  useEffect(() => {
    if (!lireToken()) return
    api('/auth/me')
      .then(setUtilisateur)
      .catch((e) => {
        if (e.statut === 401) supprimerToken()
      })
      .finally(() => setChargement(false))
  }, [])

  async function authentifier(chemin, body) {
    supprimerToken()
    const { token, utilisateur } = await api(chemin, { method: 'POST', body })
    enregistrerToken(token)
    setUtilisateur(utilisateur)
  }

  const valeur = {
    utilisateur,
    chargement,
    connexion: (email, motDePasse) => authentifier('/auth/login', { email, motDePasse }),
    inscription: (infos) => authentifier('/auth/register', infos),
    deconnexion: () => {
      supprimerToken()
      setUtilisateur(null)
    },
  }

  return <AuthContext value={valeur}>{children}</AuthContext>
}
