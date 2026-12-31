package com.fstt.boutique.dto;

import com.fstt.boutique.model.Utilisateur;

public record UtilisateurResponse(Long id, String nom, String prenom, String email, String role) {
    public static UtilisateurResponse de(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole());
    }
}
