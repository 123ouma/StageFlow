
package com.stageflow.dto.mvc;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.stageflow.entity.Stage;

public record StageForm(

    @NotBlank(message = "Le sujet est obligatoire.")
    @Size(max = 255)
    String sujet,

    @Size(max = 2000,
          message = "Maximum 2000 caractères.")
    String description,

    @NotNull(message = "La date de début est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateDebut,

    @NotNull(message = "La date de fin est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateFin,

    @NotNull(message = "Sélectionnez un étudiant.")
    Long etudiantId,

    @NotNull(message = "Sélectionnez une entreprise.")
    Long entrepriseId

) {

    public static StageForm empty() {
        return new StageForm(
            "", "",
            null, null,
            null, null
        );
    }

    public static StageForm fromEntity(Stage stage) {

        return new StageForm(
            stage.getSujet(),
            stage.getDescription(),
            stage.getDateDebut(),
            stage.getDateFin(),
            stage.getEtudiant().getId(),
            stage.getEntreprise().getId()
        );
    }

    public Stage toEntity() {

        Stage stage = new Stage();

        stage.setSujet(sujet);
        stage.setDescription(description);
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);

        return stage;
    }
}
