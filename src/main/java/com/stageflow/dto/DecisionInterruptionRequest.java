package com.stageflow.dto;
import jakarta.validation.constraints.*;
public record DecisionInterruptionRequest(@NotBlank @Pattern(regexp="ACCEPTEE|REFUSEE") String decision,
        @Size(max=3000) String commentaire) {}
