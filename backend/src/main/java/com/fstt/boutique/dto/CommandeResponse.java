package com.fstt.boutique.dto;

import com.fstt.boutique.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record CommandeResponse(Long id, LocalDateTime dateCommande, StatutCommande statut, Double montantTotal,
                               Creneau creneau, PointRetrait pointRetrait, List<Ligne> lignes) {

    public record Ligne(Long produitId, String nomProduit, Double prixUnitaire, Integer quantite) {}

    public static CommandeResponse de(Commande c) {
        return new CommandeResponse(c.getId(), c.getDateCommande(), c.getStatut(), c.getMontantTotal(),
                c.getCreneau(), c.getPointRetrait(),
                c.getLignes().stream().map(l -> new Ligne(l.getProduit() == null ? null : l.getProduit().getId(),
                        l.getNomProduit(), l.getPrixUnitaire(), l.getQuantite())).toList());
    }
}
