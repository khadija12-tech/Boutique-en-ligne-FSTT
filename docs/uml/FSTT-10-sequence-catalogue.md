# FSTT-10 : diagramme de séquence de la consultation du catalogue

```mermaid
sequenceDiagram
    autonumber
    actor E as Étudiant
    participant R as Front React
    participant C as CatalogueController
    participant CR as CategorieRepository
    participant PR as ProduitRepository
    participant B as PostgreSQL

    E->>R: Ouvre le catalogue
    R->>C: GET /api/categories
    C->>CR: findAll()
    CR->>B: Lit les catégories
    B-->>CR: catégories
    CR-->>C: catégories
    C-->>R: 200 + catégories
    R->>C: GET /api/produits?q=
    C->>PR: findByNomContainingIgnoreCase(q)
    PR->>B: Lit les produits
    B-->>PR: produits
    PR-->>C: produits
    C-->>R: 200 + produits
    R-->>E: Affiche image, nom, prix et stock

    E->>R: Choisit une catégorie ou saisit un mot-clé
    R->>C: GET /api/produits?q=...&categorieId=...
    alt Catégorie choisie
        C->>PR: findByCategorieIdAndNomContainingIgnoreCase(id, q)
    else Toutes les catégories
        C->>PR: findByNomContainingIgnoreCase(q)
    end
    PR->>B: Recherche
    B-->>PR: produits
    PR-->>C: produits
    C-->>R: 200 + produits
    R-->>E: Affiche les résultats ou « Aucun produit trouvé »
```
