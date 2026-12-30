package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record EnseignantRequest(@NotBlank @Size(max=100) String nom, @NotBlank @Size(max=100) String prenom, @NotBlank @Email @Size(max=254) String email, @Size(max=100) String specialite) {}
