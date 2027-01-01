package com.fstt.boutique.commande;

import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import com.fstt.boutique.security.JwtUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Critères d'acceptation de FSTT-13. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class ValiderCommandeTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository users;
    @Autowired CategorieRepository categories;
    @Autowired ProduitRepository produits;
    @Autowired PanierItemRepository panier;
    @Autowired CreneauRepository creneaux;
    @Autowired PointRetraitRepository points;
    @Autowired CommandeRepository commandes;
    @Autowired JwtUtil jwt;
    @Autowired EntityManager em;

    private Utilisateur sara;
    private Utilisateur omar;
    private Produit mug;
    private Produit cahier;
    private Creneau demain;
    private PointRetrait accueil;

    @BeforeEach
    void preparer() {
        sara = users.save(new Utilisateur(null, "Alami", "Sara", "sara.cmd@fstt.ac.ma", "x", "ETUDIANT"));
        omar = users.save(new Utilisateur(null, "Idrissi", "Omar", "omar.cmd@fstt.ac.ma", "x", "ETUDIANT"));
        Categorie cat = categories.save(new Categorie(null, "Test commande", ""));
        mug = produits.save(new Produit(null, "Mug", "", 45.1, 5, 1, "", cat));
        cahier = produits.save(new Produit(null, "Cahier", "", 20.2, 5, 1, "", cat));
        LocalDateTime debut = LocalDateTime.now().plusDays(1);
        demain = creneaux.save(new Creneau(null, debut, debut.plusHours(1)));
        accueil = points.save(new PointRetrait(null, "Accueil test"));
        panier.save(new PanierItem(null, sara, mug, 2));
        panier.save(new PanierItem(null, sara, cahier, 1));
        panier.save(new PanierItem(null, omar, cahier, 1));
    }

    private ResultActions valider(Utilisateur u, Long creneauId, Long pointId) throws Exception {
        return mvc.perform(post("/api/commandes/valider")
                .header("Authorization", "Bearer " + jwt.genererToken(u))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"creneauId\":%s,\"pointRetraitId\":%s}".formatted(creneauId, pointId)));
    }

    private void rienNAChange() {
        assertThat(commandes.count()).isZero();
        assertThat(panier.findByUtilisateurIdOrderById(sara.getId())).hasSize(2);
    }

    @Test
    void creeUneCommandeEnAttenteEtVideLePanier() throws Exception {
        valider(sara, demain.getId(), accueil.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.montantTotal").value(110.4))
                .andExpect(jsonPath("$.lignes.length()").value(2))
                .andExpect(jsonPath("$.pointRetrait.nom").value("Accueil test"))
                .andExpect(jsonPath("$.creneau.id").value(demain.getId()));
        assertThat(panier.findByUtilisateurIdOrderById(sara.getId())).isEmpty();
        assertThat(panier.findByUtilisateurIdOrderById(omar.getId())).hasSize(1); // le panier d'Omar est intact
    }

    @Test
    void creneauEtPointDeRetraitObligatoires() throws Exception {
        valider(sara, null, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.creneauId").exists())
                .andExpect(jsonPath("$.erreurs.pointRetraitId").exists());
        rienNAChange();
    }

    @Test
    void refuseUnCreneauOuUnPointInconnuOuPasse() throws Exception {
        Creneau hier = creneaux.save(new Creneau(null, LocalDateTime.now().minusDays(1), LocalDateTime.now().minusHours(23)));
        valider(sara, 999999L, accueil.getId()).andExpect(status().isBadRequest());
        valider(sara, demain.getId(), 999999L).andExpect(status().isBadRequest());
        valider(sara, hier.getId(), accueil.getId())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.creneauId").value("Ce créneau est déjà passé"));
        rienNAChange();
    }

    @Test
    void refuseUnPanierVideDoncUneDoubleValidation() throws Exception {
        valider(sara, demain.getId(), accueil.getId()).andExpect(status().isCreated());
        valider(sara, demain.getId(), accueil.getId())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Votre panier est vide"));
        assertThat(commandes.count()).isEqualTo(1);
    }

    @Test
    void refuseSiLeStockEstInsuffisant() throws Exception {
        mug.setQuantiteStock(1);
        valider(sara, demain.getId(), accueil.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stock insuffisant pour « Mug » : 1 disponible(s)"));
        rienNAChange();
    }

    @Test
    void demandeUneConnexion() throws Exception {
        mvc.perform(post("/api/commandes/valider").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laCommandeResteLisibleSiLeProduitEstSupprime() throws Exception {
        valider(sara, demain.getId(), accueil.getId()).andExpect(status().isCreated());
        em.flush();
        em.clear();
        produits.deleteById(mug.getId());
        em.flush();
        em.clear();
        LigneCommande ligne = commandes.findAll().get(0).getLignes().get(0);
        assertThat(ligne.getProduit()).isNull();
        assertThat(ligne.getNomProduit()).isEqualTo("Mug");
        assertThat(ligne.getPrixUnitaire()).isEqualTo(45.1);
    }
}
