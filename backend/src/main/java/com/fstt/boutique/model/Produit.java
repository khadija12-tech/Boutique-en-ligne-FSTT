package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "produits")
@Data @NoArgsConstructor @AllArgsConstructor
public class Produit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String description;
    private Double prix;
    private Integer quantiteStock;
    private Integer seuilAlerte = 5;
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}
