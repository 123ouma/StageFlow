package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST provisoire à valider avec Marwen. */
public record ProgressionDTO(Long id, Long stageId, Integer pourcentage, String description, Boolean validee, LocalDateTime dateCreation) {}
