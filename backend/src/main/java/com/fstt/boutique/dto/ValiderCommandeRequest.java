package com.fstt.boutique.dto;

import jakarta.validation.constraints.NotNull;

public record ValiderCommandeRequest(
        @NotNull(message = "Choisissez un créneau de retrait") Long creneauId,
        @NotNull(message = "Choisissez un point de retrait") Long pointRetraitId) {}
