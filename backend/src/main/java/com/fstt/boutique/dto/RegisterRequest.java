package com.fstt.boutique.dto;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record RegisterRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100, message = "Le nom est trop long") String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100, message = "Le prénom est trop long") String prenom,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "L'email n'est pas valide") String email,
        @NotNull(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 64, message = "Le mot de passe doit contenir entre 8 et 64 caractères") String motDePasse) {

    public RegisterRequest {
        nom = nom == null ? null : nom.trim();
        prenom = prenom == null ? null : prenom.trim();
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
