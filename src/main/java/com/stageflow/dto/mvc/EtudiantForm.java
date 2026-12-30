
package com.stageflow.dto.mvc;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.stageflow.entity.Etudiant;

public record EtudiantForm(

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

    @NotBlank(message = "Le matricule est obligatoire.")
    String matricule,

    @NotBlank(message = "La filière est obligatoire.")
    String filiere,

    @NotBlank(message = "Le niveau est obligatoire.")
    String niveau

) {

    public static EtudiantForm empty() {
        return new EtudiantForm(
            "", "", "", "", "", "", ""
        );
    }

    public static EtudiantForm fromEntity(Etudiant e) {

        return new EtudiantForm(
            e.getNom(),
            e.getPrenom(),
            e.getEmail(),
            "",
            e.getMatricule(),
            e.getFiliere(),
            e.getNiveau()
        );
    }

    public Etudiant toEntity() {

        return new Etudiant(
            nom,
            prenom,
            email,
            motDePasse,
            matricule,
            filiere,
            niveau
        );
    }
}
