package com.fstt.boutique.auth;

import com.fstt.boutique.model.Utilisateur;
import com.fstt.boutique.security.JwtUtil;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {
    private static final String CLE = "cle-de-test-uniquement-0123456789-abcdef";
    private final Utilisateur user = new Utilisateur(1L, "Test", "Test", "a@fstt.ac.ma", "x", "ETUDIANT");

    @Test
    void jetonValideRenvoieEmail() {
        JwtUtil jwt = new JwtUtil(CLE, 10);
        assertThat(jwt.extraireEmail(jwt.genererToken(user))).contains("a@fstt.ac.ma");
    }

    @Test
    void jetonExpireRefuse() {
        JwtUtil jwt = new JwtUtil(CLE, -1);
        assertThat(jwt.extraireEmail(jwt.genererToken(user))).isEmpty();
    }

    @Test
    void jetonSigneAvecUneAutreCleRefuse() {
        String token = new JwtUtil("", 10).genererToken(user);
        assertThat(new JwtUtil(CLE, 10).extraireEmail(token)).isEmpty();
    }

    @Test
    void texteQuelconqueRefuse() {
        JwtUtil jwt = new JwtUtil(CLE, 10);
        assertThat(jwt.extraireEmail("nimporte.quoi")).isEmpty();
        assertThat(jwt.extraireEmail("")).isEmpty();
    }
}
