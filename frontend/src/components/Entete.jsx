import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Entete() {
  const { utilisateur, chargement, deconnexion } = useAuth()
  return (
    <header className="entete">
      <Link to="/" className="marque">Boutique FSTT</Link>
      <nav>
        {chargement ? null : utilisateur ? (
          <>
            <span>{utilisateur.prenom} {utilisateur.nom}</span>
            <NavLink to="/panier">Panier</NavLink>
            {utilisateur.role === 'ADMIN' && <NavLink to="/admin" className="badge">Admin</NavLink>}
            <button type="button" className="lien" onClick={deconnexion}>Se déconnecter</button>
          </>
        ) : (
          <>
            <NavLink to="/connexion">Connexion</NavLink>
            <NavLink to="/inscription">Inscription</NavLink>
          </>
        )}
      </nav>
    </header>
  )
}
