package com.fstt.boutique.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** Lit l'en-tête "Authorization: Bearer ..." et authentifie la requête si le jeton est valide. */
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final String PREFIXE = "Bearer ";
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String entete = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (entete != null && entete.startsWith(PREFIXE)) {
            jwtUtil.extraireEmail(entete.substring(PREFIXE.length())).ifPresent(this::authentifier);
        }
        chain.doFilter(request, response);
    }

    private void authentifier(String email) {
        try {
            // Le rôle vient de la base et non du jeton : un changement de rôle est pris en compte tout de suite.
            UserDetails user = userDetailsService.loadUserByUsername(email);
            SecurityContext contexte = SecurityContextHolder.createEmptyContext();
            contexte.setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
            SecurityContextHolder.setContext(contexte);
        } catch (UsernameNotFoundException e) {
            // Compte supprimé depuis l'émission du jeton : la requête reste anonyme.
        }
    }
}
