package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record EtudiantRequest(@NotBlank @Size(max=50) String nom, @NotBlank @Size(max=50) String prenom, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=50) String matricule, @NotBlank @Size(max=100) String filiere, @NotBlank @Size(max=50) String niveau, @Size(max=72) String motDePasse) {}
