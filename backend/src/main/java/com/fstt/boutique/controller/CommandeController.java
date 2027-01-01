package com.fstt.boutique.controller;

import com.fstt.boutique.dto.*;
import com.fstt.boutique.service.CommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

/** Commandes de l'utilisateur connecté (FSTT-13). */
@RestController @RequestMapping("/api/commandes") @RequiredArgsConstructor
public class CommandeController {
    private final CommandeService commandeService;

    @PostMapping("/valider")
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeResponse valider(Principal principal, @Valid @RequestBody ValiderCommandeRequest req) {
        return commandeService.valider(principal.getName(), req);
    }
}
