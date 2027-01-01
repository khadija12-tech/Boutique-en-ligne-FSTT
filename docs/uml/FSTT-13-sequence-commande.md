# FSTT-13 : diagramme de séquence de la validation d'une commande

```mermaid
sequenceDiagram
    autonumber
    actor E as Étudiant
    participant R as Front React
    participant C as CommandeController
    participant S as CommandeService
    participant B as PostgreSQL

    E->>R: Ouvre « Valider ma commande »
    R->>R: Charge le panier, les créneaux et les points de retrait
    R-->>E: Affiche le récapitulatif et les choix
    E->>R: Choisit un créneau et un point de retrait, confirme
    R->>C: POST /api/commandes/valider (jeton)
    C->>C: Vérifie que les deux choix sont présents
    C->>S: valider(email, requête)
    Note over S,B: Une seule transaction
    S->>B: Verrouille l'utilisateur
    S->>B: Lit le créneau, le point de retrait et le panier
    B-->>S: données
    alt Choix manquant, inconnu ou créneau passé, panier vide
        C-->>R: 400 + message
        R-->>E: Affiche l'erreur, le panier est conservé
    else Stock insuffisant
        C-->>R: 409 + produit concerné
        R-->>E: Affiche l'erreur, le panier est conservé
    else Tout est valide
        S->>S: Copie le nom et le prix des produits, calcule le total
        S->>B: Enregistre la commande EN_ATTENTE et ses lignes
        S->>B: Vide le panier
        S-->>C: CommandeResponse
        C-->>R: 201 + commande
        R-->>E: Affiche le numéro, le créneau et le lieu de retrait
    end
```
