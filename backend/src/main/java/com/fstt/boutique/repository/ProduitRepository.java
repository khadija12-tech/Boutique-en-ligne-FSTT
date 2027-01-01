package com.fstt.boutique.repository;

import com.fstt.boutique.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByCategorieId(Long categorieId);
    List<Produit> findByNomContainingIgnoreCase(String keyword);
    List<Produit> findByCategorieIdAndNomContainingIgnoreCase(Long categorieId, String keyword);

    /** Produits en stock faible ou en rupture, les plus urgents d'abord (FSTT-40). */
    @Query("select p from Produit p where p.quantiteStock <= p.seuilAlerte order by p.quantiteStock, p.nom")
    List<Produit> findEnAlerteStock();
}
