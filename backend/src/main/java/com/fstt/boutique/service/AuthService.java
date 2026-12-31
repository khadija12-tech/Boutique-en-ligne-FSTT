package com.fstt.boutique.service;

import com.fstt.boutique.dto.*;
import com.fstt.boutique.exception.*;
import com.fstt.boutique.model.Utilisateur;
import com.fstt.boutique.repository.UtilisateurRepository;
import com.fstt.boutique.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class AuthService {
    private static final int BCRYPT_MAX_OCTETS = 72;

    private final UtilisateurRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final List<String> domainesEmail;

    public AuthService(UtilisateurRepository userRepo, PasswordEncoder encoder, AuthenticationManager authManager,
                       JwtUtil jwtUtil, @Value("${app.auth.domaines-email}") List<String> domainesEmail) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.domainesEmail = domainesEmail;
    }

    public AuthResponse inscrire(RegisterRequest req) {
        String domaine = req.email().substring(req.email().lastIndexOf('@') + 1);
        if (!domainesEmail.contains(domaine)) {
            throw new RequeteInvalideException("email",
                    "Utilisez votre email FSTT (@" + String.join(", @", domainesEmail) + ")");
        }
        // Un caractère accentué occupe plusieurs octets et BCrypt n'en accepte que 72.
        if (req.motDePasse().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_OCTETS) {
            throw new RequeteInvalideException("motDePasse", "Le mot de passe est trop long");
        }
        if (userRepo.existsByEmail(req.email())) throw new EmailDejaUtiliseException();

        // Le rôle est imposé ici : personne ne peut s'inscrire comme ADMIN.
        Utilisateur utilisateur = new Utilisateur(null, req.nom(), req.prenom(), req.email(),
                encoder.encode(req.motDePasse()), Utilisateur.ROLE_ETUDIANT);
        try {
            return reponse(userRepo.saveAndFlush(utilisateur));
        } catch (DataIntegrityViolationException e) { // deux inscriptions simultanées avec le même email
            throw new EmailDejaUtiliseException();
        }
    }

    public AuthResponse connecter(LoginRequest req) {
        authManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(req.email(), req.motDePasse()));
        return reponse(userRepo.findByEmail(req.email()).orElseThrow());
    }

    public UtilisateurResponse profil(String email) {
        return UtilisateurResponse.de(userRepo.findByEmail(email).orElseThrow());
    }

    private AuthResponse reponse(Utilisateur u) {
        return new AuthResponse(jwtUtil.genererToken(u), UtilisateurResponse.de(u));
    }
}
