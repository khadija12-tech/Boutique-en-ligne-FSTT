import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import './ValiderCommande.css'

// API attendues :
// GET /panier         (FSTT-33) -> [{ id, produit: { id, nom, prix }, quantite }]
// GET /creneaux       (FSTT-53) -> [{ id, debut, fin }] (créneaux à venir)
// GET /points-retrait (FSTT-53) -> [{ id, nom }]
const charger = () => Promise.all([api('/panier'), api('/creneaux'), api('/points-retrait')])

const prix = (n) => `${n.toFixed(2)} DH`
const jour = new Intl.DateTimeFormat('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' })
const heure = new Intl.DateTimeFormat('fr-FR', { hour: '2-digit', minute: '2-digit' })
const texteCreneau = ({ debut, fin }) =>
  `${jour.format(new Date(debut))}, ${heure.format(new Date(debut))} – ${heure.format(new Date(fin))}`

export default function ValiderCommande() {
  const [donnees, setDonnees] = useState(null)
  const [choix, setChoix] = useState({ creneauId: '', pointRetraitId: '' })
  const [erreur, setErreur] = useState(null)
  const [erreurs, setErreurs] = useState({})
  const [envoi, setEnvoi] = useState(false)
  const [commande, setCommande] = useState(null)

  useEffect(() => {
    charger()
      .then(([panier, creneaux, points]) => setDonnees({ panier, creneaux, points }))
      .catch((e) => setErreur(e.message))
  }, [])

  async function confirmer(e) {
    e.preventDefault()
    setErreur(null)
    setErreurs({})
    setEnvoi(true)
    try {
      setCommande(await api('/commandes/valider', {
        method: 'POST',
        body: { creneauId: Number(choix.creneauId), pointRetraitId: Number(choix.pointRetraitId) },
      }))
    } catch (err) {
      setErreurs(err.erreurs ?? {})
      if (Object.keys(err.erreurs ?? {}).length === 0) setErreur(err.message)
    } finally {
      setEnvoi(false)
    }
  }

  if (commande) {
    return (
      <section className="validation">
        <h1>Commande n° {commande.id} enregistrée</h1>
        <p>Retrait : <strong>{commande.pointRetrait.nom}</strong>, {texteCreneau(commande.creneau)}.</p>
        <p>Montant total : <strong>{prix(commande.montantTotal)}</strong>. Statut : en attente.</p>
        <p><Link to="/">Retour au catalogue</Link></p>
      </section>
    )
  }

  if (!donnees) {
    return erreur ? <p className="alerte" role="alert">{erreur}</p> : <p className="info">Chargement…</p>
  }

  const { panier, creneaux, points } = donnees
  if (panier.length === 0) {
    return (
      <section className="validation">
        <h1>Valider ma commande</h1>
        <p>Votre panier est vide. <Link to="/">Voir le catalogue</Link></p>
      </section>
    )
  }

  const total = panier.reduce((somme, i) => somme + i.produit.prix * i.quantite, 0)
  const liste = (nom, label, options, vide) => (
    <div className="champ">
      <label htmlFor={nom}>{label}</label>
      <select id={nom} required value={choix[nom]} aria-invalid={Boolean(erreurs[nom])}
        aria-describedby={erreurs[nom] ? `${nom}-erreur` : undefined}
        onChange={(e) => {
          setChoix({ ...choix, [nom]: e.target.value })
          setErreurs({ ...erreurs, [nom]: undefined })
        }}>
        <option value="">{options.length ? 'Choisir…' : vide}</option>
        {options.map((o) => <option key={o.id} value={o.id}>{o.texte}</option>)}
      </select>
      {erreurs[nom] && <small id={`${nom}-erreur`} className="erreur">{erreurs[nom]}</small>}
    </div>
  )

  return (
    <form className="validation" onSubmit={confirmer}>
      <h1>Valider ma commande</h1>
      {erreur && <p className="alerte" role="alert">{erreur}</p>}
      <table>
        <thead><tr><th>Produit</th><th>Quantité</th><th>Sous-total</th></tr></thead>
        <tbody>
          {panier.map((i) => (
            <tr key={i.id}>
              <td>{i.produit.nom}</td>
              <td>{i.quantite}</td>
              <td>{prix(i.produit.prix * i.quantite)}</td>
            </tr>
          ))}
        </tbody>
        <tfoot><tr><th colSpan="2">Total</th><td>{prix(total)}</td></tr></tfoot>
      </table>
      {liste('pointRetraitId', 'Point de retrait', points.map((p) => ({ id: p.id, texte: p.nom })), 'Aucun point disponible')}
      {liste('creneauId', 'Créneau de retrait', creneaux.map((c) => ({ id: c.id, texte: texteCreneau(c) })), 'Aucun créneau disponible')}
      <button type="submit" disabled={envoi}>{envoi ? 'Envoi…' : 'Confirmer la commande'}</button>
    </form>
  )
}
