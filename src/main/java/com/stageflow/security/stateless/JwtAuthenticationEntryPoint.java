package com.stageflow.security.stateless;

import java.io.IOException;
import com.stageflow.dto.ApiErrorDTO;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Appelé quand une requête /api/** arrive sans jeton valide : renvoie 401
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper;

    public JwtAuthenticationEntryPoint(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");
        // message fixe (aucune donnée de la requête n'est recopiée dans la réponse)
        mapper.writeValue(response.getWriter(), new ApiErrorDTO(401, "Authentification requise", request.getRequestURI()));
    }
}
