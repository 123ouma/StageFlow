package com.stageflow.security.stateless;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

// Service qui crée et vérifie les jetons JWT (aucun secret n'est écrit dans le code)
@Service
public class JwtService {

    // secret lu dans la variable d'environnement JWT_SECRET (via application.properties)
    @Value("${jwt.secret}")
    private String secret;

    // durée de validité du jeton en millisecondes
    @Value("${jwt.expiration}")
    private long expiration;

    // clé de signature, construite une seule fois au démarrage
    private SecretKey cleSignature;

    // Vérifier le secret et préparer la clé au démarrage de l'application
    @PostConstruct
    public void initialiserCle() {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        // HMAC-SHA256 exige une clé d'au moins 256 bits (32 octets)
        if (expiration <= 0) {
            throw new IllegalStateException("jwt.expiration doit être positive");
        }
        if (octets.length < 32) {
            throw new IllegalStateException("JWT_SECRET doit contenir au moins 32 caractères");
        }
        this.cleSignature = Keys.hmacShaKeyFor(octets);
    }

    // Générer un jeton contenant le nom de l'utilisateur et ses rôles
    public String generateToken(UserDetails userDetails) {
        // noms des rôles, par exemple ROLE_ADMIN
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Date maintenant = new Date();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("roles", roles)
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + expiration))
                .signWith(cleSignature)
                .compact();
    }

    // Extraire le nom de l'utilisateur contenu dans le jeton
    // lève une JwtException si la signature est fausse ou le jeton expiré
    public String extractUsername(String token) {
        return extraireTousLesClaims(token).getSubject();
    }

    // Vérifier que le jeton correspond à un utilisateur actif et qu'il n'est pas expiré
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return userDetails.getUsername().equals(username)
                && userDetails.isEnabled()
                && userDetails.isAccountNonLocked()
                && userDetails.isAccountNonExpired()
                && userDetails.isCredentialsNonExpired()
                && !estExpire(token);
    }

    // Vérifier la date d'expiration
    private boolean estExpire(String token) {
        return extraireTousLesClaims(token).getExpiration().before(new Date());
    }

    // Lire le contenu du jeton en vérifiant la signature
    private Claims extraireTousLesClaims(String token) {
        return Jwts.parser()
                .verifyWith(cleSignature)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
