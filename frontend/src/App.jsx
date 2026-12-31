import { Navigate, Route, Routes } from 'react-router-dom'
import Entete from './components/Entete'
import RouteProtegee from './auth/RouteProtegee'
import Admin from './pages/Admin'
import Accueil from './pages/Accueil'
import Connexion from './pages/Connexion'
import Inscription from './pages/Inscription'
import './App.css'

export default function App() {
  return (
    <>
      <Entete />
      <main>
        <Routes>
          <Route path="/" element={<Accueil />} />
          <Route path="/connexion" element={<Connexion />} />
          <Route path="/inscription" element={<Inscription />} />
          <Route element={<RouteProtegee role="ADMIN" />}>
            <Route path="/admin" element={<Admin />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  )
}
