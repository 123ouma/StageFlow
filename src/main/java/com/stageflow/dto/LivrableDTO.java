package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST provisoire à valider avec Marwen. */
public record LivrableDTO(Long id, Long stageId, String titre, String lien, String description, LocalDateTime dateDepot) {}
