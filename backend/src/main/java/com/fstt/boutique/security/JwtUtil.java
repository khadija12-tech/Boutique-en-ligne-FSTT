package com.fstt.boutique.security;

import com.fstt.boutique.model.Utilisateur;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/** Génère et vérifie les jetons JWT (signature HMAC-SHA). */
@Component
public class JwtUtil {
    private final SecretKey cle;
    private final Duration duree;

    public JwtUtil(@Value("${app.jwt.secret:}") String secret,
                   @Value("${app.jwt.duree-minutes:120}") long dureeMinutes) {
        this.cle = secret.isBlank()
                ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.duree = Duration.ofMinutes(dureeMinutes);
    }

    public String genererToken(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(utilisateur.getEmail())
                .claim("role", utilisateur.getRole())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(duree)))
                .signWith(cle)
                .compact();
    }

    /** Renvoie l'email contenu dans le jeton, ou vide si le jeton est falsifié, expiré ou illisible. */
    public Optional<String> extraireEmail(String token) {
        try {
            return Optional.ofNullable(
                    Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload().getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
