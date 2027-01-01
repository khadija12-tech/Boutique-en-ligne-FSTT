package com.fstt.boutique.dto;

import jakarta.validation.constraints.*;

public record QuantiteRequest(
        @NotNull(message = "La quantité est obligatoire") @Min(value = 1, message = "La quantité doit être au moins 1") Integer quantite) {}
