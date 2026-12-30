package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record AffectationRequest(@NotNull @Positive Long etudiantId, @NotNull @Positive Long enseignantId) {}
