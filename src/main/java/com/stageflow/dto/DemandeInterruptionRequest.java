package com.stageflow.dto;
import jakarta.validation.constraints.*;
public record DemandeInterruptionRequest(@NotNull @Positive Long stageId,
        @NotBlank @Size(max=3000) String motif) {}
