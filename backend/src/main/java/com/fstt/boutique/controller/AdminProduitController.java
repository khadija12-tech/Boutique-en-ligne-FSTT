package com.fstt.boutique.controller;

import com.fstt.boutique.dto.ProduitRequest;
import com.fstt.boutique.model.Categorie;
import com.fstt.boutique.model.Produit;
import com.fstt.boutique.repository.CategorieRepository;
import com.fstt.boutique.repository.ProduitRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/** Réservé au rôle ADMIN par SecurityConfig (/api/admin/**). */
@RestController @RequestMapping("/api/admin/produits") @RequiredArgsConstructor
public class AdminProduitController {
    private final ProduitRepository produits;
    private final CategorieRepository categories;

    @GetMapping
    public List<Produit> lister() {
        return produits.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produit ajouter(@Valid @RequestBody ProduitRequest req) {
        return enregistrer(new Produit(), req);
    }

    @PutMapping("/{id}")
    public Produit modifier(@PathVariable Long id, @Valid @RequestBody ProduitRequest req) {
        return enregistrer(trouver(id), req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        produits.delete(trouver(id));
    }

    private Produit trouver(Long id) {
        return produits.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
    }

    private Produit enregistrer(Produit produit, ProduitRequest req) {
        Categorie categorie = categories.findById(req.categorieId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Catégorie introuvable"));
        produit.setNom(req.nom().trim());
        produit.setDescription(req.description());
        produit.setPrix(req.prix());
        produit.setQuantiteStock(req.quantiteStock());
        produit.setImageUrl(req.imageUrl());
        produit.setCategorie(categorie);
        return produits.save(produit);
    }
}
