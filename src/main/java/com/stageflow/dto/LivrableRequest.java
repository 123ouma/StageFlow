package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record LivrableRequest(@NotNull @Positive Long stageId, @NotBlank @Size(max=200) String titre, @NotBlank @Pattern(regexp="^https?://[^\\s]+$") @Size(max=2048) String lien, @Size(max=4000) String description) {}
