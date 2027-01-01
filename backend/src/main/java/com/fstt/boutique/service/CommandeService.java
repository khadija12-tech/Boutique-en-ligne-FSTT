package com.fstt.boutique.service;

import com.fstt.boutique.dto.*;
import com.fstt.boutique.exception.RequeteInvalideException;
import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service @RequiredArgsConstructor
public class CommandeService {
    private final UtilisateurRepository utilisateurs;
    private final PanierItemRepository panier;
    private final CreneauRepository creneaux;
    private final PointRetraitRepository pointsRetrait;
    private final CommandeRepository commandes;

    /** Transforme le panier en commande EN_ATTENTE puis vide le panier. Tout est annulé en cas d'erreur. */
    @Transactional
    public CommandeResponse valider(String email, ValiderCommandeRequest req) {
        // Verrou : un double clic ne crée pas deux commandes, le second appel trouve un panier vide.
        Utilisateur utilisateur = utilisateurs.verrouillerParEmail(email).orElseThrow();

        Creneau creneau = creneaux.findById(req.creneauId())
                .orElseThrow(() -> new RequeteInvalideException("creneauId", "Ce créneau n'existe plus"));
        if (!creneau.getDebut().isAfter(LocalDateTime.now())) {
            throw new RequeteInvalideException("creneauId", "Ce créneau est déjà passé");
        }
        PointRetrait point = pointsRetrait.findById(req.pointRetraitId())
                .orElseThrow(() -> new RequeteInvalideException("pointRetraitId", "Ce point de retrait n'existe plus"));

        List<PanierItem> items = panier.findByUtilisateurIdOrderById(utilisateur.getId());
        if (items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Votre panier est vide");
        }

        Commande commande = new Commande();
        commande.setUtilisateur(utilisateur);
        commande.setCreneau(creneau);
        commande.setPointRetrait(point);
        BigDecimal total = BigDecimal.ZERO;
        for (PanierItem item : items) {
            Produit produit = item.getProduit();
            if (item.getQuantite() > produit.getQuantiteStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant pour « "
                        + produit.getNom() + " » : " + produit.getQuantiteStock() + " disponible(s)");
            }
            // FSTT-39 : décrémenter ici le stock du produit
            commande.ajouterLigne(produit, item.getQuantite());
            total = total.add(BigDecimal.valueOf(produit.getPrix()).multiply(BigDecimal.valueOf(item.getQuantite())));
        }
        commande.setMontantTotal(total.doubleValue());

        commandes.save(commande);
        panier.deleteAll(items);
        return CommandeResponse.de(commande);
    }
}
