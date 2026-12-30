package com.stageflow.controller.mvc;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantMvcController {

    public record EnseignantDemo(
        Long id,
        String nom,
        String prenom,
        String email,
        String specialite,
        int etudiants,
        String statut
    ) {
        public String initiales() {
            return prenom.substring(0, 1)
                    + nom.substring(0, 1);
        }
    }

    @GetMapping
    public String listEnseignants(
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        List<EnseignantDemo> enseignants = List.of(

            new EnseignantDemo(
                1L, "Ben Salah", "Ahmed",
                "ahmed@example.com",
                "Génie logiciel", 5, "Actif"),

            new EnseignantDemo(
                2L, "Mansour", "Sonia",
                "sonia@example.com",
                "Intelligence artificielle", 4, "Actif"),

            new EnseignantDemo(
                3L, "Trabelsi", "Mohamed",
                "mohamed@example.com",
                "Réseaux", 3, "Actif"),

            new EnseignantDemo(
                4L, "Jaziri", "Amel",
                "amel@example.com",
                "Data Science", 0, "Disponible"),

            new EnseignantDemo(
                5L, "Gharbi", "Sami",
                "sami@example.com",
                "Cybersécurité", 0, "Disponible")
        );

        model.addAttribute("enseignants", enseignants);

        model.addAttribute("totalEnseignants",
                enseignants.size());

        model.addAttribute("actifs", enseignants.stream()
                .filter(e -> e.statut().equals("Actif"))
                .count());

        model.addAttribute("disponibles", enseignants.stream()
                .filter(e -> e.statut().equals("Disponible"))
                .count());

        model.addAttribute("totalEncadres", enseignants.stream()
                .mapToInt(EnseignantDemo::etudiants)
                .sum());

        return "admin/enseignants/list";
    }
}