package com.fstt.boutique.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Ligne du panier d'un étudiant. L'API /api/panier est développée dans FSTT-33. */
@Entity
@Table(name = "panier_items", uniqueConstraints = @UniqueConstraint(columnNames = {"utilisateur_id", "produit_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PanierItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false) @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @ManyToOne(optional = false) @JoinColumn(name = "produit_id")
    @OnDelete(action = OnDeleteAction.CASCADE) // un produit supprimé disparaît des paniers
    private Produit produit;

    @Column(nullable = false)
    private Integer quantite;
}
