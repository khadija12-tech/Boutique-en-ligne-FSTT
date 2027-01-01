import { useEffect, useState } from 'react'
import { api } from '../api/client'
import Champ from '../components/Champ'
import './Admin.css'

const CATEGORIE_VIDE = { nom: '', description: '' }
const PRODUIT_VIDE = { nom: '', description: '', prix: '', quantiteStock: '', imageUrl: '', categorieId: '' }

const charger = () => Promise.all([api('/admin/categories'), api('/admin/produits'), api('/admin/alertes')])

export default function Admin() {
  const [categories, setCategories] = useState([])
  const [produits, setProduits] = useState([])
  const [alertes, setAlertes] = useState([])
  const [categorie, setCategorie] = useState(CATEGORIE_VIDE)
  const [produit, setProduit] = useState(PRODUIT_VIDE)
  const [erreur, setErreur] = useState(null)

  const afficher = ([c, p, a]) => {
    setCategories(c)
    setProduits(p)
    setAlertes(a)
  }

  useEffect(() => {
    charger().then(afficher).catch((e) => setErreur(e.message))
  }, [])

  // Exécute une action, puis recharge les listes. Renvoie true si elle a réussi.
  async function executer(action) {
    setErreur(null)
    try {
      await action()
      afficher(await charger())
      return true
    } catch (e) {
      setErreur([e.message, ...Object.values(e.erreurs ?? {})].join(' · '))
      return false
    }
  }

  const enregistrer = (ressource, { id, ...body }) =>
    executer(() => api(`/admin/${ressource}${id ? `/${id}` : ''}`, { method: id ? 'PUT' : 'POST', body }))

  async function envoyerCategorie(e) {
    e.preventDefault()
    if (await enregistrer('categories', categorie)) setCategorie(CATEGORIE_VIDE)
  }

  async function envoyerProduit(e) {
    e.preventDefault()
    if (await enregistrer('produits', produit)) setProduit(PRODUIT_VIDE)
  }

  function supprimer(ressource, element) {
    if (window.confirm(`Supprimer « ${element.nom} » ?`)) {
      executer(() => api(`/admin/${ressource}/${element.id}`, { method: 'DELETE' }))
    }
  }

  const champ = (objet, modifier, nom) => ({
    value: objet[nom] ?? '',
    onChange: (e) => modifier({ ...objet, [nom]: e.target.value }),
  })

  return (
    <div className="admin">
      <h1>Administration</h1>
      {erreur && <p className="alerte" role="alert">{erreur}</p>}

      {alertes.length > 0 && (
        <section className="alertes-stock" aria-labelledby="titre-alertes">
          <h2 id="titre-alertes">Alertes de stock ({alertes.length})</h2>
          <ul>
            {alertes.map((p) => (
              <li key={p.id}>
                <strong>{p.nom}</strong> : {p.quantiteStock === 0
                  ? 'rupture de stock'
                  : `stock faible, ${p.quantiteStock} restant(s) (seuil : ${p.seuilAlerte})`}
              </li>
            ))}
          </ul>
        </section>
      )}

      <h2>Catégories</h2>
      <form onSubmit={envoyerCategorie}>
        <Champ label="Nom" required {...champ(categorie, setCategorie, 'nom')} />
        <Champ label="Description" {...champ(categorie, setCategorie, 'description')} />
        <button type="submit">{categorie.id ? 'Modifier' : 'Ajouter'}</button>
        {categorie.id && <button type="button" onClick={() => setCategorie(CATEGORIE_VIDE)}>Annuler</button>}
      </form>
      <div className="table">
        <table>
          <thead><tr><th>Nom</th><th>Description</th><th>Actions</th></tr></thead>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td>{c.nom}</td>
                <td>{c.description}</td>
                <td>
                  <button type="button" onClick={() => setCategorie(c)}>Modifier</button>
                  <button type="button" onClick={() => supprimer('categories', c)}>Supprimer</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <h2>Produits</h2>
      <form onSubmit={envoyerProduit}>
        <Champ label="Nom" required {...champ(produit, setProduit, 'nom')} />
        <Champ label="Description" {...champ(produit, setProduit, 'description')} />
        <Champ label="Prix (DH)" type="number" min="0.01" step="0.01" required {...champ(produit, setProduit, 'prix')} />
        <Champ label="Stock" type="number" min="0" step="1" required {...champ(produit, setProduit, 'quantiteStock')} />
        <Champ label="Image (URL)" {...champ(produit, setProduit, 'imageUrl')} />
        <div className="champ">
          <label htmlFor="categorie">Catégorie</label>
          <select id="categorie" required {...champ(produit, setProduit, 'categorieId')}>
            <option value="">Choisir…</option>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.nom}</option>)}
          </select>
        </div>
        <button type="submit">{produit.id ? 'Modifier' : 'Ajouter'}</button>
        {produit.id && <button type="button" onClick={() => setProduit(PRODUIT_VIDE)}>Annuler</button>}
      </form>
      <div className="table">
        <table>
          <thead><tr><th>Image</th><th>Nom</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>Actions</th></tr></thead>
          <tbody>
            {produits.map((p) => (
              <tr key={p.id}>
                <td>{p.imageUrl && <img src={p.imageUrl} alt="" />}</td>
                <td>{p.nom}</td>
                <td>{p.categorie?.nom}</td>
                <td>{p.prix} DH</td>
                <td>{p.quantiteStock}</td>
                <td>
                  <button type="button" onClick={() => setProduit({ ...p, categorieId: p.categorie?.id ?? '' })}>Modifier</button>
                  <button type="button" onClick={() => supprimer('produits', p)}>Supprimer</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
