package com.fstt.boutique.security;

import com.fstt.boutique.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

/** Indique à Spring Security comment charger un utilisateur depuis la base. */
@Service @RequiredArgsConstructor
public class UtilisateurDetailsService implements UserDetailsService {
    private final UtilisateurRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String email) {
        return userRepo.findByEmail(email)
                .map(u -> User.withUsername(u.getEmail()).password(u.getMotDePasse()).roles(u.getRole()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }
}
