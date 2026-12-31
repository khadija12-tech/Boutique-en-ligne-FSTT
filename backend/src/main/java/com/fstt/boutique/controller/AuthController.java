package com.fstt.boutique.controller;

import com.fstt.boutique.dto.*;
import com.fstt.boutique.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.inscrire(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.connecter(req);
    }

    /** Utilisateur correspondant au jeton envoyé (utile au front après un rechargement de page). */
    @GetMapping("/me")
    public UtilisateurResponse me(Principal principal) {
        return authService.profil(principal.getName());
    }
}
