package com.fstt.boutique.dto;

import jakarta.validation.constraints.*;

public record CategorieRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 255, message = "255 caractères maximum") String nom,
        @Size(max = 255, message = "255 caractères maximum") String description) {}
