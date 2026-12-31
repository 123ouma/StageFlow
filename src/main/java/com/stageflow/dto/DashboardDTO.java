package com.stageflow.dto;

/** Les totaux non applicables au rôle restent null. */
public record DashboardDTO(Long nombreEtudiants, Long nombreEnseignants, Long nombreEntreprises,
        long nombreStages, long stagesEnCours, long stagesTermines,
        Long nombreReunions, Long nombreObservations, Long nombreProgressions,
        Long nombreLivrables) {}
