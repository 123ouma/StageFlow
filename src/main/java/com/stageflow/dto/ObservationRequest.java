package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record ObservationRequest(@NotNull @Positive Long stageId, @NotBlank @Size(max=3000) String contenu, @Size(max=3000) String recommandation) {}
