package com.fstt.boutique.exception;

public class EmailDejaUtiliseException extends RuntimeException {
    public EmailDejaUtiliseException() {
        super("Un compte existe déjà avec cet email");
    }
}
