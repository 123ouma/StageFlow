
package com.stageflow.dto.mvc;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.stageflow.entity.Enseignant;

public record EnseignantForm(

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 50)
    String nom,

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 50)
    String prenom,

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Adresse email invalide.")
    String email,

    String motDePasse,

    @NotBlank(message = "La spécialité est obligatoire.")
    String specialite

) {

    public static EnseignantForm empty() {
        return new EnseignantForm(
            "", "", "", "", ""
        );
    }

    public static EnseignantForm fromEntity(Enseignant e) {
        return new EnseignantForm(
            e.getNom(),
            e.getPrenom(),
            e.getEmail(),
            "",
            e.getSpecialite()
        );
    }

    public Enseignant toEntity() {
        return new Enseignant(
            nom,
            prenom,
            email,
            motDePasse,
            specialite
        );
    }
}
