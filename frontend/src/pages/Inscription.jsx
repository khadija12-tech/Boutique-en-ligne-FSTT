import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import Champ from '../components/Champ'

const VIDE = { nom: '', prenom: '', email: '', motDePasse: '', confirmation: '' }

export default function Inscription() {
  const { utilisateur, inscription } = useAuth()
  const { state } = useLocation()
  const [valeurs, setValeurs] = useState(VIDE)
  const [erreurs, setErreurs] = useState({})
  const [alerte, setAlerte] = useState(null)
  const [envoi, setEnvoi] = useState(false)

  if (utilisateur) return <Navigate to={state?.depuis ?? '/'} replace />

  const champ = (nom) => ({
    name: nom,
    required: true,
    value: valeurs[nom],
    erreur: erreurs[nom],
    onChange: (e) => {
      setValeurs({ ...valeurs, [nom]: e.target.value })
      setErreurs({ ...erreurs, [nom]: undefined })
    },
  })

  async function envoyer(e) {
    e.preventDefault()
    setAlerte(null)
    const { confirmation, ...infos } = valeurs
    if (confirmation !== infos.motDePasse) {
      setErreurs({ confirmation: 'Les deux mots de passe sont différents' })
      return
    }
    setErreurs({})
    setEnvoi(true)
    try {
      await inscription(infos)
    } catch (err) {
      const parChamp = err.erreurs ?? {}
      setErreurs(parChamp)
      if (Object.keys(parChamp).length === 0) setAlerte(err.message)
      setEnvoi(false)
    }
  }

  return (
    <form className="carte" onSubmit={envoyer}>
      <h1>Inscription</h1>
      {alerte && <p className="alerte" role="alert">{alerte}</p>}
      <Champ label="Nom" autoComplete="family-name" maxLength={100} {...champ('nom')} />
      <Champ label="Prénom" autoComplete="given-name" maxLength={100} {...champ('prenom')} />
      <Champ label="Email FSTT" type="email" autoComplete="email" aide="Exemple : prenom.nom@fstt.ac.ma" {...champ('email')} />
      <Champ label="Mot de passe" type="password" autoComplete="new-password" minLength={8} maxLength={64}
        aide="8 caractères minimum" {...champ('motDePasse')} />
      <Champ label="Confirmer le mot de passe" type="password" autoComplete="new-password" {...champ('confirmation')} />
      <button type="submit" disabled={envoi}>{envoi ? 'Création…' : 'Créer mon compte'}</button>
      <p>Déjà inscrit ? <Link to="/connexion" state={state}>Se connecter</Link></p>
    </form>
  )
}
