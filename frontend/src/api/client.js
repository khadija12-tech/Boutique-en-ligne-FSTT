const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
const CLE_TOKEN = 'fstt_token'

export const lireToken = () => localStorage.getItem(CLE_TOKEN)
export const enregistrerToken = (token) => localStorage.setItem(CLE_TOKEN, token)
export const supprimerToken = () => localStorage.removeItem(CLE_TOKEN)

export class ApiError extends Error {
  constructor(message, statut, erreurs = {}) {
    super(message)
    this.statut = statut
    this.erreurs = erreurs // { champ: message }
  }
}

// À utiliser pour tous les appels au back-end : ajoute le jeton JWT et uniformise les erreurs.
// Exemple : await api('/admin/produits', { method: 'POST', body: produit })
export async function api(chemin, { method = 'GET', body } = {}) {
  const token = lireToken()
  let reponse
  try {
    reponse = await fetch(API_URL + chemin, {
      method,
      headers: {
        ...(body !== undefined && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError('Le serveur est injoignable. Réessayez dans un instant.', 0)
  }
  const texte = await reponse.text()
  let donnees = null
  try {
    donnees = texte ? JSON.parse(texte) : null
  } catch {
    // réponse non JSON
  }
  if (!reponse.ok) {
    throw new ApiError(donnees?.message ?? 'Une erreur est survenue', reponse.status, donnees?.erreurs)
  }
  return donnees
}
