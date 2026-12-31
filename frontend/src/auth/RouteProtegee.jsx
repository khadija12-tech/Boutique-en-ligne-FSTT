import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'

// <Route element={<RouteProtegee />}>              : utilisateur connecté
// <Route element={<RouteProtegee role="ADMIN" />}> : administrateur uniquement
export default function RouteProtegee({ role }) {
  const { utilisateur, chargement } = useAuth()
  const { pathname } = useLocation()

  if (chargement) return <p className="info">Chargement…</p>
  if (!utilisateur) return <Navigate to="/connexion" replace state={{ depuis: pathname }} />
  if (role && utilisateur.role !== role) return <Navigate to="/" replace />
  return <Outlet />
}
