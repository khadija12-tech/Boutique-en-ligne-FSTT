package com.fstt.boutique.controller;

import com.fstt.boutique.model.Categorie;
import com.fstt.boutique.model.Produit;
import com.fstt.boutique.repository.CategorieRepository;
import com.fstt.boutique.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Lecture publique du catalogue (FSTT-10). */
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class CatalogueController {
    private final ProduitRepository produits;
    private final CategorieRepository categories;

    @GetMapping("/categories")
    public List<Categorie> categories() {
        return categories.findAll();
    }

    @GetMapping("/produits")
    public List<Produit> produits(@RequestParam(required = false) Long categorieId,
                                  @RequestParam(defaultValue = "") String q) {
        String motCle = q.trim();
        return categorieId == null
                ? produits.findByNomContainingIgnoreCase(motCle)
                : produits.findByCategorieIdAndNomContainingIgnoreCase(categorieId, motCle);
    }
}
