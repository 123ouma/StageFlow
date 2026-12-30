package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record ProgressionRequest(@NotNull @Positive Long stageId, @NotBlank @Size(max=200) String titre, @NotNull @Min(0) @Max(100) Integer pourcentage, @NotBlank @Size(max=3000) String description) {}
