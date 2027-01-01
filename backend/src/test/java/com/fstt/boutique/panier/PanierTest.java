package com.fstt.boutique.panier;

import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import com.fstt.boutique.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Critères d'acceptation de FSTT-12. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class PanierTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository users;
    @Autowired ProduitRepository produits;
    @Autowired PanierItemRepository panier;
    @Autowired JwtUtil jwt;

    private MockHttpServletRequestBuilder avec(Utilisateur u, MockHttpServletRequestBuilder r) {
        return r.header("Authorization", "Bearer " + jwt.genererToken(u)).contentType(MediaType.APPLICATION_JSON);
    }

    @Test
    void ajouterModifierRetirerSansDepasserLeStock() throws Exception {
        Utilisateur u = users.save(new Utilisateur(null, "P", "P", "panier@fstt.ac.ma", "x", "ETUDIANT"));
        Produit p = produits.findAll().get(0);
        p.setQuantiteStock(3);
        String ajout = "{\"produitId\":%d,\"quantite\":2}".formatted(p.getId());

        mvc.perform(get("/api/panier")).andExpect(status().isUnauthorized());
        mvc.perform(avec(u, post("/api/panier")).content(ajout)).andExpect(status().isCreated());
        mvc.perform(avec(u, post("/api/panier")).content(ajout)).andExpect(status().isConflict());
        Long id = panier.findByUtilisateurIdOrderById(u.getId()).get(0).getId();
        mvc.perform(avec(u, put("/api/panier/" + id)).content("{\"quantite\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantite").value(3));
        mvc.perform(avec(u, put("/api/panier/" + id)).content("{\"quantite\":4}")).andExpect(status().isConflict());
        mvc.perform(avec(u, delete("/api/panier/" + id))).andExpect(status().isNoContent());
        mvc.perform(avec(u, get("/api/panier"))).andExpect(jsonPath("$.length()").value(0));
    }
}
