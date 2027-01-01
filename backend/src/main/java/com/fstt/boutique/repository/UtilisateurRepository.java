package com.fstt.boutique.repository;

import com.fstt.boutique.model.Utilisateur;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmail(String email);

    /** Verrouille l'utilisateur jusqu'à la fin de la transaction : ses validations passent une par une. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Utilisateur u where u.email = :email")
    Optional<Utilisateur> verrouillerParEmail(String email);
}
