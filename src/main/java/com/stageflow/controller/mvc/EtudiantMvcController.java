
package com.stageflow.controller.mvc;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantMvcController {

    // Modèle temporaire pour la démonstration SSR
    public record EtudiantDemo(
            Long id,
            String nom,
            String prenom,
            String email,
            String specialite,
            String niveau,
            String statut) {

        public String initiales() {
            return prenom.substring(0, 1)
                    + nom.substring(0, 1);
        }
    }

    private final List<EtudiantDemo> etudiants = List.of(

        new EtudiantDemo(1L, "Ben Ali", "Amira",
            "amira@example.com", "GLID",
            "2ème année", "En stage"),

        new EtudiantDemo(2L, "Trabelsi", "Yassine",
            "yassine@example.com", "GLID",
            "3ème année", "En recherche"),

        new EtudiantDemo(3L, "Mansour", "Sarra",
            "sarra@example.com", "Informatique",
            "2ème année", "Terminé"),

        new EtudiantDemo(4L, "Gharbi", "Ahmed",
            "ahmed@example.com", "Réseaux",
            "3ème année", "En stage"),

        new EtudiantDemo(5L, "Jaziri", "Nour",
            "nour@example.com", "Informatique",
            "1ère année", "En recherche"),

        new EtudiantDemo(6L, "Haddad", "Mohamed",
            "mohamed@example.com", "Réseaux",
            "2ème année", "En stage")
    );

    @GetMapping
    public String listEtudiants(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String specialite,
            @RequestParam(defaultValue = "") String niveau,
            @RequestParam(defaultValue = "") String statut,
            @RequestParam(defaultValue = "0") int page,
            Model model,
            Authentication authentication) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        // Statistiques globales
        model.addAttribute("totalEtudiants", etudiants.size());

        model.addAttribute("enStage", etudiants.stream()
                .filter(e -> e.statut().equals("En stage"))
                .count());

        model.addAttribute("enRecherche", etudiants.stream()
                .filter(e -> e.statut().equals("En recherche"))
                .count());

        model.addAttribute("stageTermine", etudiants.stream()
                .filter(e -> e.statut().equals("Terminé"))
                .count());

        // Recherche et filtres
        String recherche = keyword.trim()
                .toLowerCase(Locale.ROOT);

        List<EtudiantDemo> resultats = etudiants.stream()

            .filter(e -> (
                    e.prenom() + " " + e.nom() + " "
                    + e.email() + " " + e.nom() + " "
                    + e.prenom())
                    .toLowerCase(Locale.ROOT)
                    .contains(recherche))

            .filter(e -> specialite.isBlank()
                    || e.specialite().equals(specialite))

            .filter(e -> niveau.isBlank()
                    || e.niveau().equals(niveau))

            .filter(e -> statut.isBlank()
                    || e.statut().equals(statut))

            .toList();

        // Pagination
        int size = 5;

        int totalPages = (int) Math.ceil(
                (double) resultats.size() / size);

        page = Math.max(0, Math.min(
                page, Math.max(0, totalPages - 1)));

        int debut = page * size;
        int fin = Math.min(debut + size, resultats.size());

        model.addAttribute("etudiants",
                resultats.subList(debut, fin));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());

        model.addAttribute("debut",
                resultats.isEmpty() ? 0 : debut + 1);

        model.addAttribute("fin", fin);

        // Conserver les filtres sélectionnés
        model.addAttribute("keyword", keyword);
        model.addAttribute("specialite", specialite);
        model.addAttribute("niveau", niveau);
        model.addAttribute("statut", statut);

        model.addAttribute("specialites",
                List.of("GLID", "Informatique", "Réseaux"));

        model.addAttribute("niveaux",
                List.of("1ère année", "2ème année", "3ème année"));

        model.addAttribute("statuts",
                List.of("En stage", "En recherche", "Terminé"));

        return "admin/etudiants/list";
    }
}
