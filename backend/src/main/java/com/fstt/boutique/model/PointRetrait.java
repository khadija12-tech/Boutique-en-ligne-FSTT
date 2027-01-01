package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;

/** Lieu de retrait sur le campus. La gestion (API, interface Admin) est développée dans FSTT-53. */
@Entity @Table(name = "points_retrait")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PointRetrait {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String nom;
}
