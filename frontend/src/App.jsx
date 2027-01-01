import { Navigate, Route, Routes } from 'react-router-dom'
import Entete from './components/Entete'
import RouteProtegee from './auth/RouteProtegee'
import Admin from './pages/Admin'
import Catalogue from './pages/Catalogue'
import Connexion from './pages/Connexion'
import Inscription from './pages/Inscription'
import Panier from './pages/Panier'
import ValiderCommande from './pages/ValiderCommande'
import './App.css'

export default function App() {
  return (
    <>
      <Entete />
      <main>
        <Routes>
          <Route path="/" element={<Catalogue />} />
          <Route path="/connexion" element={<Connexion />} />
          <Route path="/inscription" element={<Inscription />} />
          <Route element={<RouteProtegee />}>
            <Route path="/panier" element={<Panier />} />
            <Route path="/commande/valider" element={<ValiderCommande />} />
          </Route>
          <Route element={<RouteProtegee role="ADMIN" />}>
            <Route path="/admin" element={<Admin />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  )
}
