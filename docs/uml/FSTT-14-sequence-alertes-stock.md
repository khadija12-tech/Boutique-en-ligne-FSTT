# FSTT-14 : diagramme de séquence des alertes de stock (admin)

```mermaid
sequenceDiagram
    autonumber
    actor A as Administrateur
    participant R as Front React (Admin.jsx)
    participant S as SecurityConfig / JwtAuthFilter
    participant C as AdminAlerteController
    participant PR as ProduitRepository
    participant DB as PostgreSQL

    A->>R: Ouvre la page Administration
    R->>S: GET /api/admin/alertes (jeton)
    alt Jeton absent ou invalide
        S-->>R: 401
    else Rôle différent de ADMIN
        S-->>R: 403
    else Rôle ADMIN
        S->>C: Transmet la requête
        C->>PR: findEnAlerteStock()
        PR->>DB: Produits où quantiteStock <= seuilAlerte
        DB-->>PR: Produits triés par stock croissant
        PR-->>C: Liste de produits
        C-->>R: 200 + liste
        alt Liste vide
            R-->>A: Aucun bloc d'alerte
        else Au moins un produit
            R-->>A: Bloc « Alertes de stock » (stock faible ou rupture)
        end
    end
```

Les alertes sont rechargées après chaque ajout, modification ou suppression sur la page Administration.
La baisse du stock à la validation d'une commande fait partie de FSTT-39.
