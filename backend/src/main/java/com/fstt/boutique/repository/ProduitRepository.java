package com.fstt.boutique.repository;

import com.fstt.boutique.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByCategorieId(Long categorieId);
    List<Produit> findByNomContainingIgnoreCase(String keyword);
    List<Produit> findByCategorieIdAndNomContainingIgnoreCase(Long categorieId, String keyword);
}
