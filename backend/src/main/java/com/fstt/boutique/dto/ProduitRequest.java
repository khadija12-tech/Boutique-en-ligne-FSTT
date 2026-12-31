package com.fstt.boutique.dto;

import jakarta.validation.constraints.*;

public record ProduitRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 255, message = "255 caractères maximum") String nom,
        @Size(max = 255, message = "255 caractères maximum") String description,
        @NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être positif") Double prix,
        @NotNull(message = "Le stock est obligatoire") @PositiveOrZero(message = "Le stock ne peut pas être négatif") Integer quantiteStock,
        @Size(max = 255, message = "255 caractères maximum") String imageUrl,
        @NotNull(message = "La catégorie est obligatoire") Long categorieId) {}
