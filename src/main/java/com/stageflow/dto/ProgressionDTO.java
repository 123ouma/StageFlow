package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST. */
public record ProgressionDTO(Long id, Long stageId, String titre, Integer pourcentage, String description, Boolean validee, LocalDateTime dateCreation, String statut) {
    public ProgressionDTO(Long id, Long stageId, String titre, Integer pourcentage, String description,
                          Boolean validee, LocalDateTime dateCreation) {
        this(id, stageId, titre, pourcentage, description, validee, dateCreation,
             Boolean.TRUE.equals(validee) ? "VALIDEE" : "EN_ATTENTE");
    }
}
