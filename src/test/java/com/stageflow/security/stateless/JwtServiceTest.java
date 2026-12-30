package com.stageflow.security.stateless;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    // Clé fictive, uniquement pour tests unitaires. Ne jamais utiliser en exécution.
    private static final String TEST_KEY = "test-key-for-unit-tests-only-0123456789";
    private JwtService service;
    private UserDetails user;

    @BeforeEach
    void setup() {
        service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", TEST_KEY);
        ReflectionTestUtils.setField(service, "expiration", 60_000L);
        service.initialiserCle();
        user = User.withUsername("test-user").password("unused").roles("ETUDIANT").build();
    }

    @Test void tokenValide() {
        String token = service.generateToken(user);
        assertEquals("test-user", service.extractUsername(token));
        assertTrue(service.isTokenValid(token, user));
    }

    @Test void mauvaisUtilisateur() {
        UserDetails other = User.withUsername("other").password("unused").roles("ETUDIANT").build();
        assertFalse(service.isTokenValid(service.generateToken(user), other));
    }

    @Test void compteVerrouille() {
        UserDetails locked = User.withUsername("test-user").password("unused")
                .roles("ETUDIANT").accountLocked(true).build();
        assertFalse(service.isTokenValid(service.generateToken(user), locked));
    }

    @Test void jetonInvalide() {
        assertThrows(JwtException.class, () -> service.extractUsername("invalid.token.value"));
    }

    @Test void jetonExpire() {
        String expired = Jwts.builder().subject("test-user")
            .expiration(new Date(System.currentTimeMillis() - 60_000))
            .signWith(Keys.hmacShaKeyFor(TEST_KEY.getBytes(StandardCharsets.UTF_8)))
            .compact();
        assertThrows(JwtException.class, () -> service.extractUsername(expired));
    }

    @Test void autreSignature() {
        String token = Jwts.builder().subject("test-user")
            .expiration(new Date(System.currentTimeMillis() + 60_000))
            .signWith(Keys.hmacShaKeyFor("different-test-signing-key-1234567890".getBytes(StandardCharsets.UTF_8)))
            .compact();
        assertThrows(JwtException.class, () -> service.extractUsername(token));
    }

    @Test void cleTropCourte() {
        ReflectionTestUtils.setField(service, "secret", "short");
        assertThrows(IllegalStateException.class, service::initialiserCle);
    }
}
