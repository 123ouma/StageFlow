package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST provisoire à valider avec Marwen. */
public record EntrepriseRequest(@NotBlank @Size(max=150) String nom, @Size(max=250) String adresse, @Email @Size(max=254) String email, @Size(max=40) String telephone) {}
