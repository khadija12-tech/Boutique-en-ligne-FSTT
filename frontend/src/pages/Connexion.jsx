import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import Champ from '../components/Champ'

export default function Connexion() {
  const { utilisateur, connexion } = useAuth()
  const { state } = useLocation()
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState(null)
  const [envoi, setEnvoi] = useState(false)

  if (utilisateur) return <Navigate to={state?.depuis ?? '/'} replace />

  async function envoyer(e) {
    e.preventDefault()
    setErreur(null)
    setEnvoi(true)
    try {
      await connexion(email, motDePasse)
    } catch (err) {
      setErreur(err.message)
      setMotDePasse('')
      setEnvoi(false)
    }
  }

  return (
    <form className="carte" onSubmit={envoyer}>
      <h1>Connexion</h1>
      {erreur && <p className="alerte" role="alert">{erreur}</p>}
      <Champ label="Email FSTT" type="email" autoComplete="email" required
        value={email} onChange={(e) => setEmail(e.target.value)} />
      <Champ label="Mot de passe" type="password" autoComplete="current-password" required
        value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} />
      <button type="submit" disabled={envoi}>{envoi ? 'Connexion…' : 'Se connecter'}</button>
      <p>Pas encore de compte ? <Link to="/inscription" state={state}>S'inscrire</Link></p>
    </form>
  )
}
