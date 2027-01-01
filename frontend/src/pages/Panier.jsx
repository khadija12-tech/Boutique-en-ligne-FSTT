import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import './ValiderCommande.css'

export default function Panier() {
  const [articles, setArticles] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    api('/panier').then(setArticles).catch((e) => setErreur(e.message))
  }, [])

  async function changer(chemin, options) {
    setErreur(null)
    try {
      await api(chemin, options)
      setArticles(await api('/panier'))
    } catch (e) {
      setErreur(e.message)
    }
  }

  const total = (articles ?? []).reduce((s, a) => s + a.produit.prix * a.quantite, 0)

  return (
    <section className="validation">
      <h1>Mon panier</h1>
      {erreur && <p className="alerte" role="alert">{erreur}</p>}
      {articles === null && !erreur && <p className="info">Chargement…</p>}
      {articles?.length === 0 && <p>Votre panier est vide. <Link to="/">Voir le catalogue</Link></p>}
      {articles?.length > 0 && (
        <>
          <table>
            <thead><tr><th>Produit</th><th>Quantité</th><th>Sous-total</th><th></th></tr></thead>
            <tbody>
              {articles.map((a) => (
                <tr key={a.id}>
                  <td>{a.produit.nom}</td>
                  <td>
                    <button type="button" aria-label="Diminuer" disabled={a.quantite <= 1}
                      onClick={() => changer(`/panier/${a.id}`, { method: 'PUT', body: { quantite: a.quantite - 1 } })}>−</button>
                    {' '}{a.quantite}{' '}
                    <button type="button" aria-label="Augmenter" disabled={a.quantite >= a.produit.quantiteStock}
                      onClick={() => changer(`/panier/${a.id}`, { method: 'PUT', body: { quantite: a.quantite + 1 } })}>+</button>
                  </td>
                  <td>{(a.produit.prix * a.quantite).toFixed(2)} DH</td>
                  <td><button type="button" onClick={() => changer(`/panier/${a.id}`, { method: 'DELETE' })}>Retirer</button></td>
                </tr>
              ))}
            </tbody>
            <tfoot><tr><th colSpan="2">Total</th><td>{total.toFixed(2)} DH</td><td></td></tr></tfoot>
          </table>
          <p><Link to="/commande/valider">Valider ma commande</Link></p>
        </>
      )}
    </section>
  )
}
