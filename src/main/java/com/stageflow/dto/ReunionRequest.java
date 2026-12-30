package com.stageflow.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record ReunionRequest(@NotNull @Positive Long stageId, @NotNull LocalDateTime dateHeure, @NotBlank @Size(max=200) String sujet, @Size(max=4000) String compteRendu) {}
