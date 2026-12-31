
package com.stageflow.dto.mvc;

import jakarta.validation.constraints.NotNull;

public record AffectationForm(

    @NotNull(message = "Sélectionnez un stage.")
    Long stageId,

    @NotNull(message = "Sélectionnez un encadreur.")
    Long enseignantId

) {

    public static AffectationForm empty() {
        return new AffectationForm(null, null);
    }
}
