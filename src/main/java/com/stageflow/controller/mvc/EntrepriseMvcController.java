
package com.stageflow.controller.mvc;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseMvcController {

    public record EntrepriseDemo(
        Long id,
        String nom,
        String secteur,
        String ville,
        String email,
        int stagiaires,
        String statut
    ) {
        public String initiales() {
            return nom.substring(0, 2).toUpperCase();
        }
    }

    @GetMapping
    public String listEntreprises(
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        List<EntrepriseDemo> entreprises = List.of(

            new EntrepriseDemo(
                1L, "TechNova", "Développement logiciel",
                "Sfax", "contact@technova.example",
                3, "Partenaire"),

            new EntrepriseDemo(
                2L, "DataVision", "Intelligence artificielle",
                "Tunis", "contact@datavision.example",
                2, "Partenaire"),

            new EntrepriseDemo(
                3L, "CyberLink", "Cybersécurité",
                "Sousse", "contact@cyberlink.example",
                1, "Partenaire"),

            new EntrepriseDemo(
                4L, "DigitalCore", "Services informatiques",
                "Sfax", "contact@digitalcore.example",
                0, "En attente"),

            new EntrepriseDemo(
                5L, "CloudSoft", "Cloud et DevOps",
                "Tunis", "contact@cloudsoft.example",
                0, "En attente")
        );

        model.addAttribute("entreprises", entreprises);

        model.addAttribute("totalEntreprises",
                entreprises.size());

        model.addAttribute("partenaires", entreprises.stream()
                .filter(e -> e.statut().equals("Partenaire"))
                .count());

        model.addAttribute("enAttente", entreprises.stream()
                .filter(e -> e.statut().equals("En attente"))
                .count());

        model.addAttribute("totalStagiaires", entreprises.stream()
                .mapToInt(EntrepriseDemo::stagiaires)
                .sum());

        return "admin/entreprises/list";
    }
}
