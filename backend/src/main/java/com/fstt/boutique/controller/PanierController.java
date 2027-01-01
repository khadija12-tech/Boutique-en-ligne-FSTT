package com.fstt.boutique.controller;

import com.fstt.boutique.dto.*;
import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/** Panier de l'étudiant connecté (FSTT-33). */
@RestController
@RequestMapping("/api/panier")
@RequiredArgsConstructor
@Transactional
public class PanierController {
    private final PanierItemRepository panier;
    private final ProduitRepository produits;
    private final UtilisateurRepository utilisateurs;

    @GetMapping
    public List<PanierItem> lister(Authentication auth) {
        return panier.findByUtilisateurIdOrderById(utilisateur(auth).getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PanierItem ajouter(@Valid @RequestBody AjoutPanierRequest req, Authentication auth) {
        Utilisateur u = utilisateur(auth);
        Produit produit = produits.findById(req.produitId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        PanierItem item = panier.findByUtilisateurIdOrderById(u.getId()).stream()
                .filter(i -> i.getProduit().getId().equals(produit.getId()))
                .findFirst().orElseGet(() -> new PanierItem(null, u, produit, 0));
        long total = (long) item.getQuantite() + req.quantite();
        verifierStock(produit, total);
        item.setQuantite((int) total);
        return panier.save(item);
    }

    @PutMapping("/{id}")
    public PanierItem modifier(@PathVariable Long id, @Valid @RequestBody QuantiteRequest req, Authentication auth) {
        PanierItem item = ligne(id, auth);
        verifierStock(item.getProduit(), req.quantite());
        item.setQuantite(req.quantite());
        return item;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(@PathVariable Long id, Authentication auth) {
        panier.delete(ligne(id, auth));
    }

    // Verrou sur l'utilisateur : deux clics rapides sont traités l'un après l'autre.
    private Utilisateur utilisateur(Authentication auth) {
        return utilisateurs.verrouillerParEmail(auth.getName()).orElseThrow();
    }

    private PanierItem ligne(Long id, Authentication auth) {
        Long moi = utilisateur(auth).getId();
        return panier.findById(id).filter(i -> i.getUtilisateur().getId().equals(moi))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable"));
    }

    private void verifierStock(Produit produit, long quantite) {
        if (quantite > produit.getQuantiteStock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant : " + produit.getQuantiteStock() + " disponible(s)");
        }
    }
}
