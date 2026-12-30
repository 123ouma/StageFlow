package com.stageflow.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

/** Contrat REST. */
public record ReunionRequest(@NotNull @Positive Long stageId, @NotNull LocalDateTime dateHeure, @NotBlank @Size(max=200) String sujet, @Size(max=3000) String compteRendu) {}
