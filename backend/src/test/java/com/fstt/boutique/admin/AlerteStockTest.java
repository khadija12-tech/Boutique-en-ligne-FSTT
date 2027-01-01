package com.fstt.boutique.admin;

import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import com.fstt.boutique.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Alertes de stock faible de FSTT-14 (FSTT-40). */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class AlerteStockTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository users;
    @Autowired ProduitRepository produits;
    @Autowired JwtUtil jwt;

    private String jeton(String role) {
        return "Bearer " + jwt.genererToken(
                users.save(new Utilisateur(null, "T", "T", role.toLowerCase() + ".alerte@fstt.ac.ma", "x", role)));
    }

    private void produit(String nom, int stock, int seuil) {
        produits.save(new Produit(null, nom, "", 10.0, stock, seuil, "", null));
    }

    @Test
    void listeLesProduitsSousOuAuSeuil() throws Exception {
        produits.deleteAll();
        produit("Au-dessus", 6, 5);
        produit("Au seuil", 5, 5);
        produit("Rupture", 0, 5);

        mvc.perform(get("/api/admin/alertes").header("Authorization", jeton("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Rupture"))
                .andExpect(jsonPath("$[1].nom").value("Au seuil"));
    }

    @Test
    void accesReserveALAdmin() throws Exception {
        mvc.perform(get("/api/admin/alertes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/alertes").header("Authorization", jeton("ETUDIANT")))
                .andExpect(status().isForbidden());
    }
}
