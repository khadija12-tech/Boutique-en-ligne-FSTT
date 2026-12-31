package com.fstt.boutique.exception;

import lombok.Getter;

/** Erreur 400 liée à un champ précis du formulaire. */
@Getter
public class RequeteInvalideException extends RuntimeException {
    private final String champ;

    public RequeteInvalideException(String champ, String message) {
        super(message);
        this.champ = champ;
    }
}
