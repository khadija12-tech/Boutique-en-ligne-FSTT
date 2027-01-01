package com.fstt.boutique.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** Créneau horaire de retrait. La gestion (API, interface Admin) est développée dans FSTT-53. */
@Entity @Table(name = "creneaux")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Creneau {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime debut;
    @Column(nullable = false)
    private LocalDateTime fin;
}
