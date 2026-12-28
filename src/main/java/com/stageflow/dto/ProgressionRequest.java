package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record ProgressionRequest(@NotNull @Positive Long stageId, @NotNull @Min(0) @Max(100) Integer pourcentage, @NotBlank @Size(max=4000) String description) {}
