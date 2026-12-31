package com.fstt.boutique.auth;

import com.fstt.boutique.model.Utilisateur;
import com.fstt.boutique.repository.UtilisateurRepository;
import com.fstt.boutique.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Critères d'acceptation de FSTT-9 : validation des champs, JWT et rôles (FSTT-25). */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class AuthIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurRepository userRepo;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;

    @BeforeEach
    void creerUtilisateurs() {
        userRepo.save(new Utilisateur(null, "Alami", "Sara", "sara@fstt.ac.ma", encoder.encode("motdepasse1"), "ETUDIANT"));
        userRepo.save(new Utilisateur(null, "Chef", "Test", "chef@fstt.ac.ma", encoder.encode("motdepasse1"), "ADMIN"));
    }

    private ResultActions inscrire(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"nom":"Idrissi","prenom":"Omar","email":"%s","motDePasse":"%s","role":"ADMIN"}
                """.formatted(email, motDePasse)));
    }

    private ResultActions connecter(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","motDePasse":"%s"}
                """.formatted(email, motDePasse)));
    }

    private String bearer(String email) {
        return "Bearer " + jwtUtil.genererToken(userRepo.findByEmail(email).orElseThrow());
    }

    @Test
    void inscriptionCreeUnEtudiantAvecMotDePasseChiffre() throws Exception {
        inscrire(" Omar@FSTT.ac.ma ", "motdepasse1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.utilisateur.email").value("omar@fstt.ac.ma"))
                .andExpect(jsonPath("$.utilisateur.role").value("ETUDIANT")) // "role":"ADMIN" envoyé est ignoré
                .andExpect(jsonPath("$.utilisateur.motDePasse").doesNotExist());
        String enBase = userRepo.findByEmail("omar@fstt.ac.ma").orElseThrow().getMotDePasse();
        assertThat(enBase).isNotEqualTo("motdepasse1");
        assertThat(encoder.matches("motdepasse1", enBase)).isTrue();
    }

    @Test
    void inscriptionRefuseUnEmailHorsFstt() throws Exception {
        inscrire("omar@gmail.com", "motdepasse1")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.email").exists());
        inscrire("omar@fstt.ac.ma.pirate.com", "motdepasse1").andExpect(status().isBadRequest());
    }

    @Test
    void inscriptionRefuseLesChampsInvalides() throws Exception {
        inscrire("pas-un-email", "court")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.email").exists())
                .andExpect(jsonPath("$.erreurs.motDePasse").exists());
        inscrire("omar@fstt.ac.ma", "é".repeat(40))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.motDePasse").exists());
    }

    @Test
    void inscriptionRefuseUnEmailDejaUtilise() throws Exception {
        inscrire("SARA@fstt.ac.ma", "motdepasse1")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.erreurs.email").exists());
    }

    @Test
    void connexionRenvoieUnJeton() throws Exception {
        connecter("sara@fstt.ac.ma", "motdepasse1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.utilisateur.role").value("ETUDIANT"));
    }

    @Test
    void identifiantsInvalidesDonnentLeMemeMessageClair() throws Exception {
        for (String email : new String[] {"sara@fstt.ac.ma", "inconnu@fstt.ac.ma"}) {
            connecter(email, "mauvais-mdp")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
        }
    }

    @Test
    void profilDemandeUnJetonValide() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer faux.jeton")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer("sara@fstt.ac.ma")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("sara@fstt.ac.ma"));
    }

    @Test
    void zoneAdminReserveeAuRoleAdmin() throws Exception {
        mvc.perform(get("/api/admin/verif")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/verif").header("Authorization", bearer("sara@fstt.ac.ma")))
                .andExpect(status().isForbidden());
        // 404 : l'ADMIN passe la sécurité, la route n'existe simplement pas encore (FSTT-11)
        mvc.perform(get("/api/admin/verif").header("Authorization", bearer("chef@fstt.ac.ma")))
                .andExpect(status().isNotFound());
    }
}
