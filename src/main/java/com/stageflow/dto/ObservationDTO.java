package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST provisoire à valider avec Marwen. */
public record ObservationDTO(Long id, Long stageId, String contenu, String recommandation, LocalDateTime dateCreation) {}
