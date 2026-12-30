
package com.stageflow.dto.mvc;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.stageflow.entity.Entreprise;

public record EntrepriseForm(

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 255)
    String nom,

    @NotBlank(message = "L'adresse est obligatoire.")
    @Size(max = 255)
    String adresse,

    @Email(message = "Adresse email invalide.")
    @Size(max = 255)
    String email,

    @Size(max = 30)
    String telephone

) {

    public static EntrepriseForm empty() {
        return new EntrepriseForm("", "", "", "");
    }

    public static EntrepriseForm fromEntity(Entreprise e) {
        return new EntrepriseForm(
            e.getNom(),
            e.getAdresse(),
            e.getEmail(),
            e.getTelephone()
        );
    }

    public Entreprise toEntity() {
        return new Entreprise(
            nom,
            adresse,
            email,
            telephone
        );
    }
}
