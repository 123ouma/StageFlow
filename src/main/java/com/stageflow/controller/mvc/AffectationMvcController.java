
package com.stageflow.controller.mvc;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/affectations")
public class AffectationMvcController {

    public record AffectationDemo(
        Long id,
        String etudiant,
        String specialite,
        String encadreur,
        String sujet,
        String entreprise,
        String dateAffectation,
        String statut
    ) {
        public String initiales() {
            String[] mots = etudiant.split(" ");

            return mots[0].substring(0, 1)
                    + mots[mots.length - 1].substring(0, 1);
        }
    }

    @GetMapping
    public String listAffectations(
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        List<AffectationDemo> affectations = List.of(

            new AffectationDemo(
                1L,
                "Amira Ben Ali",
                "GLID",
                "Ahmed Ben Salah",
                "Plateforme de gestion intelligente",
                "TechNova",
                "15/12/2026",
                "Confirmée"),

            new AffectationDemo(
                2L,
                "Yassine Trabelsi",
                "GLID",
                "Sonia Mansour",
                "Assistant conversationnel IA",
                "DataVision",
                "18/12/2026",
                "En attente"),

            new AffectationDemo(
                3L,
                "Ahmed Gharbi",
                "Réseaux",
                "Mohamed Trabelsi",
                "Application de supervision réseau",
                "CyberLink",
                "20/12/2026",
                "Confirmée"),

            new AffectationDemo(
                4L,
                "Sarra Mansour",
                "Informatique",
                "Ahmed Ben Salah",
                "Développement d'une application web",
                "TechNova",
                "25/06/2026",
                "Clôturée"),

            new AffectationDemo(
                5L,
                "Mohamed Haddad",
                "Réseaux",
                "Non affecté",
                "Automatisation du déploiement CI/CD",
                "CloudSoft",
                "—",
                "Non affectée")
        );

        model.addAttribute("affectations", affectations);

        model.addAttribute("totalAffectations",
                affectations.size());

        model.addAttribute("confirmees", affectations.stream()
                .filter(a -> a.statut().equals("Confirmée"))
                .count());

        model.addAttribute("enAttente", affectations.stream()
                .filter(a -> a.statut().equals("En attente"))
                .count());

        model.addAttribute("nonAffectees", affectations.stream()
                .filter(a -> a.statut().equals("Non affectée"))
                .count());

        return "admin/affectations/list";
    }
}
