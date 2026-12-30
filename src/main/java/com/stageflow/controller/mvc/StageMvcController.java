
package com.stageflow.controller.mvc;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/stages")
public class StageMvcController {

    public record StageDemo(
        Long id,
        String sujet,
        String etudiant,
        String entreprise,
        String encadreur,
        String type,
        String dateDebut,
        String dateFin,
        String statut
    ) {}

    @GetMapping
    public String listStages(
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        List<StageDemo> stages = List.of(

            new StageDemo(
                1L,
                "Plateforme de gestion intelligente",
                "Amira Ben Ali",
                "TechNova",
                "Ahmed Ben Salah",
                "PFE",
                "01/02/2027",
                "31/07/2027",
                "En cours"),

            new StageDemo(
                2L,
                "Assistant conversationnel IA",
                "Yassine Trabelsi",
                "DataVision",
                "Sonia Mansour",
                "PFE",
                "01/02/2027",
                "31/07/2027",
                "En attente"),

            new StageDemo(
                3L,
                "Application de supervision réseau",
                "Ahmed Gharbi",
                "CyberLink",
                "Mohamed Trabelsi",
                "PFE",
                "15/02/2027",
                "15/08/2027",
                "En cours"),

            new StageDemo(
                4L,
                "Développement d'une application web",
                "Sarra Mansour",
                "TechNova",
                "Ahmed Ben Salah",
                "Stage d'été",
                "01/07/2026",
                "31/08/2026",
                "Terminé"),

            new StageDemo(
                5L,
                "Automatisation du déploiement CI/CD",
                "Mohamed Haddad",
                "CloudSoft",
                "Sonia Mansour",
                "PFE",
                "01/02/2027",
                "31/07/2027",
                "En attente")
        );

        model.addAttribute("stages", stages);

        model.addAttribute("totalStages", stages.size());

        model.addAttribute("enCours", stages.stream()
                .filter(s -> s.statut().equals("En cours"))
                .count());

        model.addAttribute("enAttente", stages.stream()
                .filter(s -> s.statut().equals("En attente"))
                .count());

        model.addAttribute("termines", stages.stream()
                .filter(s -> s.statut().equals("Terminé"))
                .count());

        return "admin/stages/list";
    }
}
