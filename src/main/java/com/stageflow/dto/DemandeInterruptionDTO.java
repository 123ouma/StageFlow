package com.stageflow.dto;
import java.time.LocalDateTime;
/** Contrat REST proposé, en attente de validation du modèle métier commun. */
public record DemandeInterruptionDTO(Long id, Long stageId, String motif, String statut,
        String avisEnseignant, String decisionAdministrateur, LocalDateTime dateDemande) {}
