package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record AffectationRequest(@NotNull @Positive Long etudiantId, @NotNull @Positive Long enseignantId) {}
