package com.stageflow.dto;
import jakarta.validation.constraints.*;
public record AvisInterruptionRequest(@NotBlank @Pattern(regexp="FAVORABLE|DEFAVORABLE") String avis,
        @Size(max=3000) String commentaire) {}
