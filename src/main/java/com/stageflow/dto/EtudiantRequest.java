package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record EtudiantRequest(@NotBlank @Size(max=100) String nom, @NotBlank @Size(max=100) String prenom, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=50) String matricule) {}
