package com.stageflow.dto;


/** Contrat REST. */
public record EtudiantDTO(Long id, String nom, String prenom, String email, String matricule, String filiere, String niveau) {}
