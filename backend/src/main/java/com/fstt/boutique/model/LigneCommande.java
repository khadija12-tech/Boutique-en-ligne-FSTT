package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Le nom et le prix sont copiés : la commande ne change pas si l'admin modifie ou supprime le produit. */
@Entity @Table(name = "lignes_commande")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LigneCommande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne @JoinColumn(name = "produit_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Produit produit; // null si le produit a été supprimé depuis

    @Column(nullable = false)
    private String nomProduit;
    @Column(nullable = false)
    private Double prixUnitaire;
    @Column(nullable = false)
    private Integer quantite;
}
