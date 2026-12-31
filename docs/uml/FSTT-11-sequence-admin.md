# FSTT-11 : diagramme de séquence de la gestion des produits (admin)

```mermaid
sequenceDiagram
    autonumber
    actor A as Administrateur
    participant R as Front React
    participant S as SecurityConfig / JwtAuthFilter
    participant C as AdminProduitController
    participant CR as CategorieRepository
    participant PR as ProduitRepository

    A->>R: Ajoute ou modifie un produit
    R->>S: POST ou PUT /api/admin/produits (jeton)
    alt Jeton absent ou invalide
        S-->>R: 401
    else Rôle différent de ADMIN
        S-->>R: 403
    else Rôle ADMIN
        S->>C: Transmet la requête
        C->>C: Valide les champs
        alt Champs invalides
            C-->>R: 400 + erreurs par champ
        else Champs valides
            opt Modification
                C->>PR: findById(id), 404 si absent
            end
            C->>CR: findById(categorieId), 400 si absente
            C->>PR: save(produit)
            PR-->>C: produit
            C-->>R: 201 (ajout) ou 200 (modification)
            R->>S: GET /api/admin/produits et /api/admin/categories
            S-->>R: Listes à jour
        end
    end

    A->>R: Supprime un produit
    R-->>A: Demande de confirmation
    A->>R: Confirme
    R->>S: DELETE /api/admin/produits/{id}
    S->>C: Transmet si rôle ADMIN
    C->>PR: findById(id), 404 si absent
    C->>PR: delete(produit)
    C-->>R: 204
```

Les catégories suivent le même principe (`AdminCategorieController`), avec deux refus en plus (409) :
nom déjà utilisé, et suppression d'une catégorie qui contient encore des produits.
