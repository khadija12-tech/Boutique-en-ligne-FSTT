package com.fstt.boutique.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Format commun des erreurs : { "message": "...", "erreurs": { "champ": "..." } } */
@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErreurResponse(String message, Map<String, String> erreurs) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurResponse validation(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> erreurs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return new ErreurResponse("Certains champs sont invalides", erreurs);
    }

    @ExceptionHandler(RequeteInvalideException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurResponse requeteInvalide(RequeteInvalideException e) {
        return new ErreurResponse(e.getMessage(), Map.of(e.getChamp(), e.getMessage()));
    }

    @ExceptionHandler(EmailDejaUtiliseException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErreurResponse emailDejaUtilise(EmailDejaUtiliseException e) {
        return new ErreurResponse(e.getMessage(), Map.of("email", e.getMessage()));
    }

    // Même message que l'email existe ou non, pour ne pas révéler quels comptes existent.
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErreurResponse identifiantsInvalides(AuthenticationException e) {
        return new ErreurResponse("Email ou mot de passe incorrect", Map.of());
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<ErreurResponse> statut(org.springframework.web.server.ResponseStatusException e) {
        return org.springframework.http.ResponseEntity.status(e.getStatusCode())
                .body(new ErreurResponse(e.getReason(), Map.of()));
    }
}
