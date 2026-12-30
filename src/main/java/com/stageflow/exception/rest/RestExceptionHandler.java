package com.stageflow.exception.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.stageflow.dto.ApiErrorDTO;

import jakarta.servlet.http.HttpServletRequest;

// Gère les erreurs des contrôleurs REST uniquement (pas les contrôleurs MVC de Oumayma)
@RestControllerAdvice(basePackages = "com.stageflow.controller.rest")
public class RestExceptionHandler {

    // 400 : données invalides (validation des champs)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> gererValidation(MethodArgumentNotValidException ex,
                                                       HttpServletRequest request) {
        return construire(HttpStatus.BAD_REQUEST, "Données invalides", request);
    }

    // 400 : corps JSON mal formé
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDTO> gererJsonInvalide(HttpMessageNotReadableException ex,
                                                         HttpServletRequest request) {
        return construire(HttpStatus.BAD_REQUEST, "Corps de requête invalide", request);
    }

    // 401 : identifiants incorrects lors du login
    @ExceptionHandler({BadCredentialsException.class, AccountStatusException.class})
    public ResponseEntity<ApiErrorDTO> gererIdentifiantsInvalides(org.springframework.security.core.AuthenticationException ex,
                                                                  HttpServletRequest request) {
        return construire(HttpStatus.UNAUTHORIZED, "Identifiants incorrects", request);
    }

    // 403 : utilisateur authentifié sans le rôle nécessaire (méthodes protégées par @Secured)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDTO> gererAccesInterdit(AccessDeniedException ex,
                                                          HttpServletRequest request) {
        return construire(HttpStatus.FORBIDDEN, "Accès interdit", request);
    }

    // 404 : ressource introuvable
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> gererNonTrouve(ResourceNotFoundException ex,
                                                      HttpServletRequest request) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 409 : conflit avec une règle métier
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiErrorDTO> gererConflit(ConflictException ex,
                                                    HttpServletRequest request) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // Exceptions levées par les services métier

    @ExceptionHandler(com.stageflow.exception.ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> gererMetierNonTrouve(com.stageflow.exception.ResourceNotFoundException ex,
                                                            HttpServletRequest request) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(com.stageflow.exception.BusinessException.class)
    public ResponseEntity<ApiErrorDTO> gererRegleMetier(com.stageflow.exception.BusinessException ex,
                                                        HttpServletRequest request) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(com.stageflow.exception.ForbiddenOperationException.class)
    public ResponseEntity<ApiErrorDTO> gererOperationInterdite(com.stageflow.exception.ForbiddenOperationException ex,
                                                               HttpServletRequest request) {
        return construire(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessUnavailableException.class)
    public ResponseEntity<ApiErrorDTO> gererIndisponible(BusinessUnavailableException ex,
                                                       HttpServletRequest request) {
        return construire(HttpStatus.SERVICE_UNAVAILABLE, "Service métier non raccordé", request);
    }

    // Construire la réponse d'erreur au format commun
    private ResponseEntity<ApiErrorDTO> construire(HttpStatus statut, String message,
                                                   HttpServletRequest request) {
        ApiErrorDTO erreur = new ApiErrorDTO(statut.value(), message, request.getRequestURI());
        return ResponseEntity.status(statut).body(erreur);
    }
}
