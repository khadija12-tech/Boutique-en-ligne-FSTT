package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "utilisateurs")
@Data @NoArgsConstructor @AllArgsConstructor
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    @Column(unique = true, nullable = false)
    private String email;
    private String motDePasse;
    private String role; // "ETUDIANT" ou "ADMIN"
}
