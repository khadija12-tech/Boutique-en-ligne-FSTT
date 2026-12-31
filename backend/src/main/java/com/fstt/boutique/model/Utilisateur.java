package com.fstt.boutique.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "utilisateurs")
@Data @NoArgsConstructor @AllArgsConstructor
public class Utilisateur {
    public static final String ROLE_ETUDIANT = "ETUDIANT";
    public static final String ROLE_ADMIN = "ADMIN";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String prenom;
    @Column(unique = true, nullable = false)
    private String email;
    @JsonIgnore @ToString.Exclude
    @Column(nullable = false)
    private String motDePasse; // toujours chiffré avec BCrypt
    @Column(nullable = false)
    private String role; // "ETUDIANT" ou "ADMIN"
}
