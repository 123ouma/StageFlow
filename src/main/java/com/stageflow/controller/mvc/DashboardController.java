
package com.stageflow.controller.mvc;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.stageflow.entity.Stage;
import com.stageflow.enums.StatutStage;
import com.stageflow.service.IStageService;

@Controller
public class DashboardController {

    private final IStageService stageService;

    public DashboardController(IStageService stageService) {
        this.stageService = stageService;
    }

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // DTO POUR LES STAGES RECENTS

    public record RecentStage(
        Long id,
        String etudiant,
        String initiales,
        String filiere,
        String entreprise,
        String encadreur,
        String dateDebut,
        String statut,
        String statutClass
    ) {

        public static RecentStage from(Stage s) {

            String prenom = s.getEtudiant().getPrenom();
            String nom = s.getEtudiant().getNom();

            String initiales =
                (prenom.isBlank() ? "" : prenom.substring(0, 1))
                + (nom.isBlank() ? "" : nom.substring(0, 1));

            return new RecentStage(

                s.getId(),

                prenom + " " + nom,

                initiales.toUpperCase(Locale.ROOT),

                s.getEtudiant().getFiliere(),

                s.getEntreprise().getNom(),

                s.getEnseignant() == null
                    ? "Non affecté"
                    : s.getEnseignant().getPrenom()
                        + " " + s.getEnseignant().getNom(),

                s.getDateDebut().format(DATE_FORMAT),

                switch (s.getStatut()) {
                    case PLANIFIE -> "Planifié";
                    case EN_COURS -> "En cours";
                    case TERMINE -> "Terminé";
                    case ANNULE -> "Annulé";
                },

                switch (s.getStatut()) {
                    case PLANIFIE -> "pending";
                    case EN_COURS -> "ongoing";
                    case TERMINE -> "completed";
                    case ANNULE -> "cancelled";
                }
            );
        }
    }

    // REDIRECTION SELON LE ROLE

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ADMIN"))) {

            return "redirect:/admin/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ENSEIGNANT"))) {

            return "redirect:/enseignant/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ETUDIANT"))) {

            return "redirect:/etudiant/dashboard";
        }

        return "redirect:/login?error";
    }

    // DASHBOARD ADMINISTRATEUR

    @GetMapping("/admin/dashboard")
    @Transactional(readOnly = true)
    public String adminDashboard(
            Authentication authentication,
            Model model) {

        model.addAttribute(
            "username", authentication.getName());

        model.addAttribute(
            "role", "Administrateur");

        Map<String, Long> stats =
            stageService.getStatistiques();

        List<Stage> stages =
            stageService.findAll();

        // COMPTEURS

        model.addAttribute("totalEtudiants",
            stats.getOrDefault("TOTAL_ETUDIANTS", 0L));

        model.addAttribute("totalEnseignants",
            stats.getOrDefault("TOTAL_ENSEIGNANTS", 0L));

        model.addAttribute("totalEntreprises",
            stats.getOrDefault("TOTAL_ENTREPRISES", 0L));

        model.addAttribute("totalStages",
            stats.getOrDefault("TOTAL_STAGES", 0L));

        model.addAttribute("planifies",
            stats.getOrDefault("PLANIFIE", 0L));

        model.addAttribute("enCours",
            stats.getOrDefault("EN_COURS", 0L));

        model.addAttribute("termines",
            stats.getOrDefault("TERMINE", 0L));

        model.addAttribute("annules",
            stats.getOrDefault("ANNULE", 0L));

        long affectes = stages.stream()
            .filter(s -> s.getEnseignant() != null)
            .count();

        model.addAttribute("affectes", affectes);

        model.addAttribute(
            "nonAffectes", stages.size() - affectes);

        // GRAPHIQUE MENSUEL

        List<String> months = new ArrayList<>();
        List<Long> debuts = new ArrayList<>();
        List<Long> fins = new ArrayList<>();

        YearMonth currentMonth = YearMonth.now();

        DateTimeFormatter monthFormat =
            DateTimeFormatter.ofPattern(
                "MMM yyyy", Locale.FRENCH);

        for (int i = 5; i >= 0; i--) {

            YearMonth month = currentMonth.minusMonths(i);

            months.add(month.format(monthFormat));

            long stagesDebut = stages.stream()

                .filter(s -> s.getDateDebut() != null)

                .filter(s -> s.getStatut()
                    != StatutStage.ANNULE)

                .filter(s -> YearMonth.from(
                    s.getDateDebut()).equals(month))

                .count();

            long stagesFin = stages.stream()

                .filter(s -> s.getStatut()
                    == StatutStage.TERMINE)

                .filter(s -> s.getDateFin() != null)

                .filter(s -> YearMonth.from(
                    s.getDateFin()).equals(month))

                .count();

            debuts.add(stagesDebut);
            fins.add(stagesFin);
        }

        model.addAttribute(
            "chartMonths", String.join("|", months));

        model.addAttribute(
            "chartDebuts",
            String.join(",", debuts.stream()
                .map(String::valueOf).toList()));

        model.addAttribute(
            "chartFins",
            String.join(",", fins.stream()
                .map(String::valueOf).toList()));

        // STAGES RECENTS

        List<RecentStage> recentStages = stages.stream()

            .sorted((a, b) ->
                b.getId().compareTo(a.getId()))

            .limit(5)

            .map(RecentStage::from)

            .toList();

        model.addAttribute(
            "recentStages", recentStages);

        return "admin/dashboard";
    }

    // DASHBOARD ENSEIGNANT

    @GetMapping("/enseignant/dashboard")
    public String enseignantDashboard(
            Authentication authentication,
            Model model) {

        model.addAttribute(
            "username", authentication.getName());

        model.addAttribute("role", "Enseignant");

        return "enseignant/dashboard";
    }

    // DASHBOARD ETUDIANT

    @GetMapping("/etudiant/dashboard")
    public String etudiantDashboard(
            Authentication authentication,
            Model model) {

        model.addAttribute(
            "username", authentication.getName());

        model.addAttribute("role", "Étudiant");

        return "etudiant/dashboard";
    }
}
