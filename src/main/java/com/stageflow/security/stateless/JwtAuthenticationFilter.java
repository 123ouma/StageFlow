package com.stageflow.security.stateless;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Filtre qui lit le jeton dans l'en-tête "Authorization" (Bearer)
// Il n'agit que sur les URLs /api/** (voir StatelessSecurityConfig)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // pour vérifier les jetons
    private final JwtService jwtService;

    // service commun défini par le projet (ne pas le redéfinir ici)
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // Ne jamais traiter une URL hors /api/ (double sécurité, en plus de securityMatcher)
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return false; // ce filtre est construit uniquement dans la chaîne API
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // pas de jeton Bearer : on laisse la chaîne décider (401 si la route est protégée)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // retirer le préfixe "Bearer " (7 caractères)
        String token = authHeader.substring(7).trim();

        try {
            String username = jwtService.extractUsername(token);

            // authentifier seulement si la requête ne l'est pas déjà
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails utilisateur = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(token, utilisateur)) {
                    UsernamePasswordAuthenticationToken authentification =
                            new UsernamePasswordAuthenticationToken(
                                    utilisateur, null, utilisateur.getAuthorities());

                    authentification.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // authentification valable uniquement pour cette requête (mode Stateless)
                    SecurityContextHolder.getContext().setAuthentication(authentification);
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            // jeton invalide, expiré ou utilisateur inconnu : pas d'authentification
            // la chaîne répondra 401 via JwtAuthenticationEntryPoint
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
