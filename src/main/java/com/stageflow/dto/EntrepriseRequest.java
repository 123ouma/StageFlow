package com.stageflow.dto;

import jakarta.validation.constraints.*;

/** Contrat REST. */
public record EntrepriseRequest(@NotBlank @Size(max=150) String nom, @NotBlank @Size(max=250) String adresse, @Email @Size(max=254) String email, @Size(max=40) String telephone) {}
