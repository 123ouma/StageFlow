package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record LivrableRequest(@NotNull @Positive Long stageId, @NotBlank @Size(max=200) String titre, @NotBlank @Pattern(regexp="^https?://[^\\s]+$") @Size(max=2048) String lien, @Size(max=2000) String description) {}
