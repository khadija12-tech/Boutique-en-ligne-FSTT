import { useAuth } from '../auth/AuthContext'

// Page provisoire : le catalogue (FSTT-10) prendra sa place.
export default function Accueil() {
  const { utilisateur } = useAuth()
  return (
    <section className="accueil">
      <h1>{utilisateur ? `Bienvenue, ${utilisateur.prenom}` : 'Boutique en ligne FSTT'}</h1>
      <p>{utilisateur ? 'Vous êtes connecté à la boutique.' : 'Connectez-vous avec votre email FSTT pour accéder à la boutique.'}</p>
    </section>
  )
}
