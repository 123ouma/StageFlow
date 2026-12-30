package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record EnseignantRequest(@NotBlank @Size(max=50) String nom, @NotBlank @Size(max=50) String prenom, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=100) String specialite, @Size(max=72) String motDePasse) {}
