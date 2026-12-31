package com.fstt.boutique.controller;

import com.fstt.boutique.dto.CategorieRequest;
import com.fstt.boutique.model.Categorie;
import com.fstt.boutique.repository.CategorieRepository;
import com.fstt.boutique.repository.ProduitRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/** Réservé au rôle ADMIN par SecurityConfig (/api/admin/**). */
@RestController @RequestMapping("/api/admin/categories") @RequiredArgsConstructor
public class AdminCategorieController {
    private final CategorieRepository categories;
    private final ProduitRepository produits;

    @GetMapping
    public List<Categorie> lister() {
        return categories.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categorie ajouter(@Valid @RequestBody CategorieRequest req) {
        return enregistrer(new Categorie(), req);
    }

    @PutMapping("/{id}")
    public Categorie modifier(@PathVariable Long id, @Valid @RequestBody CategorieRequest req) {
        return enregistrer(trouver(id), req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        Categorie categorie = trouver(id);
        if (!produits.findByCategorieId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette catégorie contient des produits : supprimez-les ou déplacez-les d'abord");
        }
        categories.delete(categorie);
    }

    private Categorie trouver(Long id) {
        return categories.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable"));
    }

    private Categorie enregistrer(Categorie categorie, CategorieRequest req) {
        String nom = req.nom().trim();
        boolean dejaPris = categories.findAll().stream()
                .anyMatch(c -> c.getNom().equalsIgnoreCase(nom) && !c.getId().equals(categorie.getId()));
        if (dejaPris) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une catégorie porte déjà ce nom");
        }
        categorie.setNom(nom);
        categorie.setDescription(req.description());
        return categories.save(categorie);
    }
}
