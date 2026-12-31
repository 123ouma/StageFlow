package com.stageflow.dto;
import java.time.LocalDateTime;
public record EtapeProgressionDTO(Long id, Long stageId, String titre, Integer pourcentage,
        String description, Boolean validee, LocalDateTime dateCreation, String statut) {
    public static EtapeProgressionDTO from(ProgressionDTO p) {
        return new EtapeProgressionDTO(p.id(), p.stageId(), p.titre(), p.pourcentage(),
                p.description(), p.validee(), p.dateCreation(), p.statut());
    }
}
