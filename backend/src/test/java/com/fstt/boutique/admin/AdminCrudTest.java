package com.fstt.boutique.admin;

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

/** Critères d'acceptation de FSTT-11. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class AdminCrudTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository users;
    @Autowired CategorieRepository categories;
    @Autowired ProduitRepository produits;
    @Autowired JwtUtil jwt;

    private MockHttpServletRequestBuilder en(String role, MockHttpServletRequestBuilder requete) {
        String email = role.toLowerCase() + ".test@fstt.ac.ma";
        Utilisateur u = users.findByEmail(email)
                .orElseGet(() -> users.save(new Utilisateur(null, "T", "T", email, "x", role)));
        return requete.header("Authorization", "Bearer " + jwt.genererToken(u)).contentType(MediaType.APPLICATION_JSON);
    }

    private String produit(double prix, Long categorieId) {
        return "{\"nom\":\"Mug\",\"prix\":%s,\"quantiteStock\":3,\"categorieId\":%d}".formatted(prix, categorieId);
    }

    @Test
    void accesReserveALAdmin() throws Exception {
        mvc.perform(get("/api/admin/produits")).andExpect(status().isUnauthorized());
        mvc.perform(en("ETUDIANT", get("/api/admin/produits"))).andExpect(status().isForbidden());
        mvc.perform(en("ADMIN", get("/api/admin/produits"))).andExpect(status().isOk());
    }

    @Test
    void ajouterModifierSupprimer() throws Exception {
        mvc.perform(en("ADMIN", post("/api/admin/categories")).content("{\"nom\":\"Test\"}"))
                .andExpect(status().isCreated());
        Long catId = categories.findAll().stream().filter(c -> c.getNom().equals("Test")).findFirst().orElseThrow().getId();

        mvc.perform(en("ADMIN", post("/api/admin/produits")).content(produit(30, catId)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.categorie.nom").value("Test"));
        Long id = produits.findByCategorieId(catId).get(0).getId();

        mvc.perform(en("ADMIN", put("/api/admin/produits/" + id)).content(produit(45, catId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.prix").value(45.0));
        mvc.perform(en("ADMIN", delete("/api/admin/categories/" + catId))).andExpect(status().isConflict());
        mvc.perform(en("ADMIN", delete("/api/admin/produits/" + id))).andExpect(status().isNoContent());
        mvc.perform(en("ADMIN", delete("/api/admin/categories/" + catId))).andExpect(status().isNoContent());
    }

    @Test
    void refuseUnNomTropLong() throws Exception {
        mvc.perform(en("ADMIN", post("/api/admin/categories")).content("{\"nom\":\"%s\"}".formatted("a".repeat(256))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.nom").exists());
    }

    @Test
    void refuseLesDonneesInvalides() throws Exception {
        mvc.perform(en("ADMIN", post("/api/admin/produits")).content(produit(-1, 1L)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.prix").exists());
        mvc.perform(en("ADMIN", delete("/api/admin/produits/999999"))).andExpect(status().isNotFound());
    }
}
