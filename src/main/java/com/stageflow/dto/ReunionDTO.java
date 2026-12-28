package com.stageflow.dto;

import java.time.LocalDateTime;

/** Contrat REST provisoire à valider avec Marwen. */
public record ReunionDTO(Long id, Long stageId, LocalDateTime dateHeure, String sujet, String compteRendu) {}
