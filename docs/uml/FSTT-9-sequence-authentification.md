# FSTT-9 : diagramme de séquence de l'authentification (JWT)

```mermaid
sequenceDiagram
    autonumber
    actor E as Étudiant
    participant R as Front React
    participant F as JwtAuthFilter
    participant C as AuthController
    participant S as AuthService
    participant J as JwtUtil
    participant B as PostgreSQL

    rect rgb(235, 242, 252)
    Note over E,B: Inscription
    E->>R: Remplit le formulaire
    R->>C: POST /api/auth/register
    C->>C: Valide les champs
    C->>S: inscrire(requête)
    S->>S: Vérifie le domaine de l'email
    S->>B: existsByEmail(email)
    B-->>S: résultat
    alt Champ ou domaine invalide, email déjà utilisé
        C-->>R: 400 ou 409 + erreurs par champ
        R-->>E: Affiche l'erreur sous le champ
    else Inscription valide
        S->>S: Chiffre le mot de passe (BCrypt)
        S->>B: Enregistre l'utilisateur, rôle ETUDIANT
        S->>J: genererToken(utilisateur)
        J-->>S: jeton JWT signé
        S-->>C: AuthResponse
        C-->>R: 201 + jeton + utilisateur
        R-->>E: Utilisateur connecté
    end
    end

    rect rgb(238, 248, 240)
    Note over E,B: Connexion
    E->>R: Saisit email et mot de passe
    R->>C: POST /api/auth/login
    C->>S: connecter(requête)
    S->>B: Cherche l'utilisateur par email
    B-->>S: utilisateur ou vide
    S->>S: Compare le mot de passe (BCrypt)
    alt Identifiants invalides
        C-->>R: 401 « Email ou mot de passe incorrect »
        R-->>E: Affiche le message d'erreur
    else Identifiants valides
        S->>J: genererToken(utilisateur)
        J-->>S: jeton JWT signé
        S-->>C: AuthResponse
        C-->>R: 200 + jeton + utilisateur
        R->>R: Enregistre le jeton
        R-->>E: Utilisateur connecté
    end
    end

    rect rgb(253, 246, 232)
    Note over E,B: Accès à une ressource protégée
    R->>F: GET /api/auth/me (Authorization: Bearer jeton)
    F->>J: extraireEmail(jeton)
    J-->>F: email, ou vide si invalide ou expiré
    alt Jeton absent, invalide ou expiré
        F-->>R: 401 « Vous devez être connecté »
    else Jeton valide
        F->>B: Charge l'utilisateur et son rôle
        B-->>F: utilisateur
        alt Rôle insuffisant (/api/admin/**)
            F-->>R: 403 « Accès refusé »
        else Rôle autorisé
            F->>C: Transmet la requête authentifiée
            C-->>R: 200 + données
        end
    end
    end
```

Simplifications : la recherche de l'utilisateur et la comparaison du mot de passe passent par
l'`AuthenticationManager` de Spring Security, et les réponses 401 et 403 des ressources protégées
sont produites par la chaîne de filtres configurée dans `SecurityConfig`.
