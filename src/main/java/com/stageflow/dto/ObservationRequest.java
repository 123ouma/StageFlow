package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record ObservationRequest(@NotNull @Positive Long stageId, @NotBlank @Size(max=4000) String contenu, @Size(max=4000) String recommandation) {}
