import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import './Catalogue.css'

export default function Catalogue() {
  const [categories, setCategories] = useState([])
  const [produits, setProduits] = useState(null)
  const [categorieId, setCategorieId] = useState('')
  const [recherche, setRecherche] = useState('')
  const [erreur, setErreur] = useState(null)
  const [message, setMessage] = useState(null)
  const { utilisateur } = useAuth()

  async function ajouter(p) {
    try {
      await api('/panier', { method: 'POST', body: { produitId: p.id, quantite: 1 } })
      setMessage(`${p.nom} ajouté au panier`)
    } catch (e) {
      setMessage(`${p.nom} : ${e.message}`)
    }
  }

  useEffect(() => {
    api('/categories').then(setCategories).catch((e) => setErreur(e.message))
  }, [])

  useEffect(() => {
    let annule = false
    const params = new URLSearchParams({ q: recherche })
    if (categorieId) params.set('categorieId', categorieId)
    api(`/produits?${params}`)
      .then((p) => {
        if (annule) return
        setProduits(p)
        setErreur(null)
      })
      .catch((e) => {
        if (!annule) setErreur(e.message)
      })
    return () => {
      annule = true // ignore les réponses d'une ancienne recherche
    }
  }, [categorieId, recherche])

  return (
    <section className="catalogue">
      <h1>Catalogue</h1>
      <div className="filtres">
        <input type="search" aria-label="Rechercher un produit" placeholder="Rechercher un produit…"
          value={recherche} onChange={(e) => setRecherche(e.target.value)} />
        <select aria-label="Catégorie" value={categorieId} onChange={(e) => setCategorieId(e.target.value)}>
          <option value="">Toutes les catégories</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.nom}</option>)}
        </select>
      </div>
      {erreur && <p className="alerte" role="alert">{erreur}</p>}
      {message && <p className="info" role="status">{message}</p>}
      {produits === null && !erreur && <p className="info">Chargement…</p>}
      {produits?.length === 0 && <p className="info">Aucun produit trouvé.</p>}
      <ul className="grille">
        {produits?.map((p) => (
          <li key={p.id}>
            {p.imageUrl ? <img src={p.imageUrl} alt={p.nom} /> : <div className="sans-image">Pas d’image</div>}
            <h2>{p.nom}</h2>
            <p>{p.prix} DH</p>
            <p className={p.quantiteStock > 0 ? 'dispo' : 'rupture'}>
              {p.quantiteStock > 0 ? `En stock (${p.quantiteStock})` : 'Rupture de stock'}
            </p>
            {utilisateur && (
              <button type="button" disabled={p.quantiteStock <= 0} onClick={() => ajouter(p)}>Ajouter au panier</button>
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}
