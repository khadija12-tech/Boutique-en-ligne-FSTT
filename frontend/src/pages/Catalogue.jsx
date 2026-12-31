import { useEffect, useState } from 'react'
import { api } from '../api/client'
import './Catalogue.css'

export default function Catalogue() {
  const [categories, setCategories] = useState([])
  const [produits, setProduits] = useState(null)
  const [categorieId, setCategorieId] = useState('')
  const [recherche, setRecherche] = useState('')
  const [erreur, setErreur] = useState(null)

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
          </li>
        ))}
      </ul>
    </section>
  )
}
