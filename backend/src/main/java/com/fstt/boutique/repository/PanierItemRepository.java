package com.fstt.boutique.repository;

import com.fstt.boutique.model.PanierItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PanierItemRepository extends JpaRepository<PanierItem, Long> {
    List<PanierItem> findByUtilisateurIdOrderById(Long utilisateurId);
}
