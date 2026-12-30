package com.stageflow.dto;

import java.time.LocalDate;

/** Contrat REST provisoire à valider avec Marwen. */
public record StageDTO(Long id, String sujet, String description, LocalDate dateDebut, LocalDate dateFin, String statut, Long etudiantId, Long enseignantId, Long entrepriseId, String etudiantNom, String enseignantNom, String entrepriseNom) {}
