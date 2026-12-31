package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record AffectationRequest(@Positive Long etudiantId, @NotNull @Positive Long enseignantId, @Positive Long stageId) {
    public AffectationRequest(Long etudiantId, Long enseignantId) {
        this(etudiantId, enseignantId, null);
    }
    @AssertTrue(message="Indiquer exactement un stageId ou un etudiantId")
    public boolean isCibleValide() { return (stageId != null) != (etudiantId != null); }
}
