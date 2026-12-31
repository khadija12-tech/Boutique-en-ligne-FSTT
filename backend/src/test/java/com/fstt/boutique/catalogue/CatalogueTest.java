package com.fstt.boutique.catalogue;

import com.fstt.boutique.model.*;
import com.fstt.boutique.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Critères d'acceptation de FSTT-10. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class CatalogueTest {
    @Autowired MockMvc mvc;
    @Autowired CategorieRepository categories;
    @Autowired ProduitRepository produits;

    private Categorie categorie;

    @BeforeEach
    void preparer() {
        categorie = categories.save(new Categorie(null, "Test catalogue", ""));
        produits.save(new Produit(null, "Zzz Clavier", "", 100.0, 3, 1, "", categorie));
        produits.save(new Produit(null, "Zzz Souris", "", 50.0, 0, 1, "", categorie));
    }

    @Test
    void filtreParCategorie() throws Exception {
        mvc.perform(get("/api/produits").param("categorieId", categorie.getId().toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rechercheParMotCleSansTenirCompteDeLaCasse() throws Exception {
        mvc.perform(get("/api/produits").param("q", "zzz CLAV"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Zzz Clavier"));
    }

    @Test
    void combineCategorieEtRecherche() throws Exception {
        mvc.perform(get("/api/produits").param("categorieId", categorie.getId().toString()).param("q", "souris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].quantiteStock").value(0));
    }

    @Test
    void categoriesVisiblesSansConnexion() throws Exception {
        mvc.perform(get("/api/categories")).andExpect(status().isOk());
    }
}
