package com.fstt.boutique.controller;

import com.fstt.boutique.model.Produit;
import com.fstt.boutique.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Alertes de stock faible (FSTT-40). Réservé au rôle ADMIN par SecurityConfig (/api/admin/**). */
@RestController @RequestMapping("/api/admin/alertes") @RequiredArgsConstructor
public class AdminAlerteController {
    private final ProduitRepository produits;

    @GetMapping
    public List<Produit> lister() {
        return produits.findEnAlerteStock();
    }
}
