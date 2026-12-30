package com.stageflow.security.stateless;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Configuration Stateless (JWT) réservée aux routes /api/**
// La configuration Stateful (SsrSecurityConfig, de Oumayma) gère toutes les autres routes
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class StatelessSecurityConfig {

    // origines Angular autorisées, lues depuis application.properties
    @Value("${app.cors.allowed-origins}")
    private String[] originesAutorisees;

    // Chaîne prioritaire (@Order(1)) pour /api/**
    // @Order est placé sur la méthode @Bean : c'est l'ordre des chaînes qui compte
    @Bean
    @Order(1)
    public SecurityFilterChain statelessFilterChain(HttpSecurity http,
                                                    JwtService jwtService,
                                                    UserDetailsService userDetailsService,
                                                    JwtAuthenticationEntryPoint entryPoint,
                                                    JwtAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
            // cette chaîne ne s'applique qu'aux URLs /api/**
            .securityMatcher("/api", "/api/**")

            // CORS pour Angular (préflight OPTIONS accepté sans jeton)
            .cors(cors -> cors.configurationSource(apiCorsConfigurationSource()))

            // pas de CSRF ici : le jeton JWT remplace la session (la chaîne SSR garde son CSRF)
            .csrf(csrf -> csrf.disable())

            // aucune session HTTP créée
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // autorisations : seul le login est public
            // les règles par rôle seront ajoutées après validation avec le groupe
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                    .anyRequest().authenticated())

            // réponses 401 et 403 au format JSON
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(entryPoint)
                    .accessDeniedHandler(accessDeniedHandler))

            // filtre JWT placé avant le filtre de login classique, dans cette chaîne seulement
            .addFilterBefore(new JwtAuthenticationFilter(jwtService, userDetailsService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Source CORS limitée à /api/**
    private UrlBasedCorsConfigurationSource apiCorsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(originesAutorisees));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // le jeton est envoyé dans l'en-tête Authorization, pas dans les cookies
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

}
