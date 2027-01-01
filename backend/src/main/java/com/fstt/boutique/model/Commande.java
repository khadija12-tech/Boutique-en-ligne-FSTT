package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "commandes")
@Getter @Setter @NoArgsConstructor
public class Commande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private LocalDateTime dateCommande = LocalDateTime.now();

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(nullable = false)
    private Double montantTotal;

    @ManyToOne(optional = false) @JoinColumn(name = "creneau_id")
    private Creneau creneau;

    @ManyToOne(optional = false) @JoinColumn(name = "point_retrait_id")
    private PointRetrait pointRetrait;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    public void ajouterLigne(Produit produit, int quantite) {
        lignes.add(new LigneCommande(null, this, produit, produit.getNom(), produit.getPrix(), quantite));
    }
}
