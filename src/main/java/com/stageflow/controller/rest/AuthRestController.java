package com.stageflow.controller.rest;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import com.stageflow.dto.LoginRequest;
import com.stageflow.dto.LoginResponse;
import com.stageflow.security.stateless.JwtService;

// Contrôleur REST d'authentification : POST /api/auth/login
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    // vérifie le nom d'utilisateur et le mot de passe (bean fourni par la configuration de sécurité)
    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    // génère le jeton JWT
    @Autowired
    private JwtService jwtService;

    // POST /api/auth/login : renvoie un jeton si les identifiants sont corrects
    @SecurityRequirements
    @PostMapping(value = "/login",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) throws Exception {

        // lève BadCredentialsException si les identifiants sont faux (géré par RestExceptionHandler)
        Authentication authentication = authenticationConfiguration.getAuthenticationManager().authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails utilisateur = (UserDetails) authentication.getPrincipal();

        // générer le jeton à partir de l'utilisateur authentifié
        String token = jwtService.generateToken(utilisateur);

        // récupérer les noms des rôles
        List<String> roles = utilisateur.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new LoginResponse(token, utilisateur.getUsername(), roles);
    }
}
