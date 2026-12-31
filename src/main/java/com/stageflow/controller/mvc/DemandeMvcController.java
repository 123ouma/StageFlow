
package com.stageflow.controller.mvc;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/demandes")
public class DemandeMvcController {

    public record DemandeDemo(
        Long id,
        String etudiant,
        String specialite,
        String type,
        String objet,
        String description,
        String date,
        String statut
    ) {
        public String initiales() {
            String[] mots = etudiant.split(" ");

            return mots[0].substring(0, 1)
                + mots[mots.length - 1].substring(0, 1);
        }
    }

    @GetMapping
    public String listDemandes(
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        List<DemandeDemo> demandes = List.of(

            new DemandeDemo(
                1L,
                "Amira Ben Ali",
                "GLID",
                "Convention",
                "Demande de convention de stage",
                "Convention nécessaire pour commencer le PFE.",
                "28/12/2026",
                "En attente"),

            new DemandeDemo(
                2L,
                "Yassine Trabelsi",
                "GLID",
                "Affectation",
                "Demande d'encadreur académique",
                "Affectation d'un encadreur spécialisé en IA.",
                "27/12/2026",
                "En attente"),

            new DemandeDemo(
                3L,
                "Ahmed Gharbi",
                "Réseaux",
                "Validation",
                "Validation du sujet de stage",
                "Validation du sujet de supervision réseau.",
                "25/12/2026",
                "Acceptée"),

            new DemandeDemo(
                4L,
                "Sarra Mansour",
                "Informatique",
                "Attestation",
                "Attestation de stage",
                "Demande d'attestation de fin de stage.",
                "22/12/2026",
                "Acceptée"),

            new DemandeDemo(
                5L,
                "Mohamed Haddad",
                "Réseaux",
                "Modification",
                "Changement d'entreprise",
                "Demande de changement de l'entreprise d'accueil.",
                "20/12/2026",
                "Refusée"),

            new DemandeDemo(
                6L,
                "Nour Jaziri",
                "GLID",
                "Convention",
                "Demande de convention de PFE",
                "Préparation des documents administratifs.",
                "29/12/2026",
                "En attente")
        );

        model.addAttribute("demandes", demandes);

        model.addAttribute("totalDemandes",
                demandes.size());

        model.addAttribute("enAttente", demandes.stream()
                .filter(d -> d.statut().equals("En attente"))
                .count());

        model.addAttribute("acceptees", demandes.stream()
                .filter(d -> d.statut().equals("Acceptée"))
                .count());

        model.addAttribute("refusees", demandes.stream()
                .filter(d -> d.statut().equals("Refusée"))
                .count());

        return "admin/demandes/list";
    }
}
