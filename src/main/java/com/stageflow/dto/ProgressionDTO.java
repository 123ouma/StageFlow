package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST. */
public record ProgressionDTO(Long id, Long stageId, String titre, Integer pourcentage, String description, Boolean validee, LocalDateTime dateCreation) {}
