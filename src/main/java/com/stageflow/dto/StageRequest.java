package com.stageflow.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

/** Creation ou modification d'un stage. Le statut est ignore a la creation (PLANIFIE). */
public record StageRequest(@NotBlank @Size(max=250) String sujet, @Size(max=2000) String description, @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin, @NotNull @Positive Long etudiantId, @NotNull @Positive Long entrepriseId, @Pattern(regexp="PLANIFIE|EN_COURS|TERMINE|ANNULE") String statut) {}
