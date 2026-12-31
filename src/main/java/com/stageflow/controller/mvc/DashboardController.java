
package com.stageflow.controller.mvc;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.stageflow.entity.Stage;
import com.stageflow.entity.Enseignant;
import com.stageflow.entity.Utilisateur;

import com.stageflow.enums.StatutStage;
import com.stageflow.enums.StatutProgression;

import com.stageflow.service.IStageService;
import com.stageflow.service.IUtilisateurService;
import com.stageflow.service.IReunionService;
import com.stageflow.service.IProgressionService;

import com.stageflow.exception.ForbiddenOperationException;

@Controller
public class DashboardController {

    private final IStageService stageService;
    private final IUtilisateurService utilisateurService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;

    public DashboardController(
            IStageService stageService,
            IUtilisateurService utilisateurService,
            IReunionService reunionService,
            IProgressionService progressionService) {

        this.stageService = stageService;
        this.utilisateurService = utilisateurService;
        this.reunionService = reunionService;
        this.progressionService = progressionService;
    }

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ==========================================
    // DTO DASHBOARD ADMINISTRATEUR
    // ==========================================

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

    // ==========================================
    // DTO DASHBOARD ENSEIGNANT
    // ==========================================

    public record TeacherStage(
        Long id,
        String etudiant,
        String filiere,
        String sujet,
        String entreprise,
        String statut,
        String statutClass
    ) {

        public static TeacherStage from(Stage s) {

            return new TeacherStage(

                s.getId(),

                s.getEtudiant().getPrenom()
                    + " " + s.getEtudiant().getNom(),

                s.getEtudiant().getFiliere(),

                s.getSujet(),

                s.getEntreprise().getNom(),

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

    public record TeacherMeeting(
        String objet,
        String etudiant,
        LocalDateTime dateHeure
    ) {

        public String dateFormatee() {

            return dateHeure.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            );
        }
    }

    // ==========================================
    // REDIRECTION SELON LE ROLE
    // ==========================================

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

    // ==========================================
    // DASHBOARD ADMINISTRATEUR
    // ==========================================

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

        // AFFECTATIONS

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

    // ==========================================
    // DASHBOARD ENSEIGNANT
    // ==========================================

    @GetMapping("/enseignant/dashboard")
    @Transactional(readOnly = true)
    public String enseignantDashboard(
            Authentication authentication,
            Model model) {

        // RECUPERATION DE L'UTILISATEUR CONNECTE

        Utilisateur utilisateur =
            utilisateurService.getUtilisateurConnecte();

        if (!(utilisateur instanceof Enseignant enseignant)) {

            throw new ForbiddenOperationException(
                "Accès réservé aux enseignants."
            );
        }

        // RECUPERATION DES STAGES DE L'ENSEIGNANT

        List<Stage> stages =
            stageService.findByEnseignant(enseignant.getId());

        // INFORMATIONS PERSONNELLES

        model.addAttribute(
            "username", authentication.getName());

        model.addAttribute("role", "Enseignant");

        model.addAttribute(
            "prenom", enseignant.getPrenom());

        model.addAttribute(
            "nom", enseignant.getNom());

        model.addAttribute(
            "specialite", enseignant.getSpecialite());

        // NOMBRE D'ETUDIANTS DISTINCTS

        long totalEtudiants = stages.stream()
            .map(s -> s.getEtudiant().getId())
            .distinct()
            .count();

        // STATISTIQUES DES STAGES

        long planifies = stages.stream()
            .filter(s -> s.getStatut()
                == StatutStage.PLANIFIE)
            .count();

        long enCours = stages.stream()
            .filter(s -> s.getStatut()
                == StatutStage.EN_COURS)
            .count();

        long termines = stages.stream()
            .filter(s -> s.getStatut()
                == StatutStage.TERMINE)
            .count();

        long annules = stages.stream()
            .filter(s -> s.getStatut()
                == StatutStage.ANNULE)
            .count();

        // REUNIONS ET PROGRESSIONS

        long totalReunions = 0;

        long progressionsEnAttente = 0;

        List<TeacherMeeting> prochainesReunions =
            new ArrayList<>();

        LocalDateTime maintenant = LocalDateTime.now();

        for (Stage stage : stages) {

            // REUNIONS DU STAGE

            var reunions =
                reunionService.findByStage(stage.getId());

            totalReunions += reunions.size();

            for (var reunion : reunions) {

                if (reunion.getDateHeure() != null
                    && !reunion.getDateHeure()
                        .isBefore(maintenant)) {

                    prochainesReunions.add(

                        new TeacherMeeting(

                            reunion.getObjet(),

                            stage.getEtudiant().getPrenom()
                                + " "
                                + stage.getEtudiant().getNom(),

                            reunion.getDateHeure()
                        )
                    );
                }
            }

            // PROGRESSIONS EN ATTENTE DE VALIDATION

            progressionsEnAttente +=
                progressionService.findByStage(stage.getId())

                    .stream()

                    .filter(p -> p.getStatut()
                        == StatutProgression.EN_ATTENTE)

                    .count();
        }

        // TRI DES PROCHAINES REUNIONS

        prochainesReunions.sort(
            Comparator.comparing(
                TeacherMeeting::dateHeure)
        );

        // ENVOI DES STATISTIQUES A THYMELEAF

        model.addAttribute(
            "totalEtudiants", totalEtudiants);

        model.addAttribute(
            "totalStages", stages.size());

        model.addAttribute("planifies", planifies);

        model.addAttribute("enCours", enCours);

        model.addAttribute("termines", termines);

        model.addAttribute("annules", annules);

        model.addAttribute(
            "totalReunions", totalReunions);

        model.addAttribute(
            "progressionsEnAttente",
            progressionsEnAttente);

        // LES CINQ DERNIERS STAGES PAR IDENTIFIANT

        List<TeacherStage> mesStages = stages.stream()

            .sorted(
                Comparator.comparing(Stage::getId)
                    .reversed()
            )

            .limit(5)

            .map(TeacherStage::from)

            .toList();

        model.addAttribute("mesStages", mesStages);

        // LES CINQ PROCHAINES REUNIONS

        model.addAttribute(

            "prochainesReunions",

            prochainesReunions.stream()
                .limit(5)
                .toList()
        );

        return "enseignant/dashboard";
    }
 // ==========================================
 // DTO DASHBOARD ETUDIANT
 // ==========================================

 public record StudentStage(
     Long id,
     String sujet,
     String entreprise,
     String encadreur,
     String dateDebut,
     String dateFin,
     String statut,
     String statutClass
 ) {

     public static StudentStage from(Stage s) {

         return new StudentStage(

             s.getId(),

             s.getSujet(),

             s.getEntreprise().getNom(),

             s.getEnseignant() == null
                 ? "Non affecté"
                 : s.getEnseignant().getPrenom()
                     + " " + s.getEnseignant().getNom(),

             s.getDateDebut().format(DATE_FORMAT),

             s.getDateFin().format(DATE_FORMAT),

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

 public record StudentMeeting(
     String objet,
     String sujetStage,
     LocalDateTime dateHeure
 ) {

     public String dateFormatee() {

         return dateHeure.format(
             DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
         );
     }
 }

 public record StudentProgression(
     Long id,
     String titre,
     String sujetStage,
     Integer pourcentage,
     String statut,
     String statutClass,
     LocalDateTime dateDeclaration
 ) {

     public String dateFormatee() {

         return dateDeclaration.format(
             DateTimeFormatter.ofPattern("dd/MM/yyyy")
         );
     }
 }

 // ==========================================
 // DASHBOARD ETUDIANT
 // ==========================================

 @GetMapping("/etudiant/dashboard")
 @Transactional(readOnly = true)
 public String etudiantDashboard(
         Authentication authentication,
         Model model) {

     Utilisateur utilisateur =
         utilisateurService.getUtilisateurConnecte();

     if (!(utilisateur instanceof
             com.stageflow.entity.Etudiant etudiant)) {

         throw new ForbiddenOperationException(
             "Accès réservé aux étudiants."
         );
     }

     // INFORMATIONS PERSONNELLES

     model.addAttribute(
         "username", authentication.getName());

     model.addAttribute("role", "Étudiant");

     model.addAttribute("prenom", etudiant.getPrenom());
     model.addAttribute("nom", etudiant.getNom());
     model.addAttribute("matricule", etudiant.getMatricule());
     model.addAttribute("filiere", etudiant.getFiliere());
     model.addAttribute("niveau", etudiant.getNiveau());

     // STAGES DE L'ETUDIANT CONNECTE

     List<Stage> stages =
         stageService.findByEtudiant(etudiant.getId());

     long stagesEnCours = stages.stream()
         .filter(s -> s.getStatut()
             == StatutStage.EN_COURS)
         .count();

     long totalReunions = 0;
     long totalLivrables = 0;
     long totalObservations = 0;

     long progressionsValidees = 0;
     long progressionsEnAttente = 0;
     long progressionsACorriger = 0;

     List<StudentMeeting> prochainesReunions =
         new ArrayList<>();

     List<StudentProgression> progressions =
         new ArrayList<>();

     LocalDateTime maintenant = LocalDateTime.now();

     for (Stage stage : stages) {

         // LIVRABLES ET OBSERVATIONS

         totalLivrables += stage.getLivrables().size();

         totalObservations += stage.getObservations().size();

         // REUNIONS

         var reunions =
             reunionService.findByStage(stage.getId());

         totalReunions += reunions.size();

         for (var reunion : reunions) {

             if (reunion.getDateHeure() != null
                 && !reunion.getDateHeure()
                     .isBefore(maintenant)) {

                 prochainesReunions.add(

                     new StudentMeeting(
                         reunion.getObjet(),
                         stage.getSujet(),
                         reunion.getDateHeure()
                     )
                 );
             }
         }

         // PROGRESSIONS

         var progressionsStage =
             progressionService.findByStage(stage.getId());

         for (var progression : progressionsStage) {

             switch (progression.getStatut()) {

                 case VALIDEE -> progressionsValidees++;

                 case EN_ATTENTE -> progressionsEnAttente++;

                 case A_CORRIGER -> progressionsACorriger++;
             }

             progressions.add(

                 new StudentProgression(

                     progression.getId(),

                     progression.getTitre(),

                     stage.getSujet(),

                     progression.getPourcentage(),

                     switch (progression.getStatut()) {

                         case VALIDEE -> "Validée";

                         case EN_ATTENTE -> "En attente";

                         case A_CORRIGER -> "À corriger";
                     },

                     switch (progression.getStatut()) {

                         case VALIDEE -> "completed";

                         case EN_ATTENTE -> "pending";

                         case A_CORRIGER -> "cancelled";
                     },

                     progression.getDateDeclaration()
                 )
             );
         }
     }

     // TRI DES REUNIONS

     prochainesReunions.sort(
         Comparator.comparing(
             StudentMeeting::dateHeure)
     );

     // TRI DES PROGRESSIONS

     progressions.sort(
         Comparator.comparing(
             StudentProgression::dateDeclaration)
             .reversed()
     );

     // STATISTIQUES

     model.addAttribute(
         "totalStages", stages.size());

     model.addAttribute(
         "stagesEnCours", stagesEnCours);

     model.addAttribute(
         "totalReunions", totalReunions);

     model.addAttribute(
         "totalLivrables", totalLivrables);

     model.addAttribute(
         "totalObservations", totalObservations);

     model.addAttribute(
         "totalProgressions", progressions.size());

     model.addAttribute(
         "progressionsValidees", progressionsValidees);

     model.addAttribute(
         "progressionsEnAttente", progressionsEnAttente);

     model.addAttribute(
         "progressionsACorriger", progressionsACorriger);

     // TAUX DE VALIDATION DES PROGRESSIONS

     long tauxValidation = progressions.isEmpty()
         ? 0
         : Math.round(
             progressionsValidees * 100.0
                 / progressions.size()
         );

     model.addAttribute(
         "tauxValidation", tauxValidation);

     // LISTE DES STAGES

     model.addAttribute(

         "mesStages",

         stages.stream()
             .sorted(
                 Comparator.comparing(Stage::getId)
                     .reversed()
             )
             .map(StudentStage::from)
             .toList()
     );

     // PROCHAINES REUNIONS

     model.addAttribute(

         "prochainesReunions",

         prochainesReunions.stream()
             .limit(5)
             .toList()
     );

     // DERNIERES PROGRESSIONS

     model.addAttribute(

         "dernieresProgressions",

         progressions.stream()
             .limit(5)
             .toList()
     );

     return "etudiant/dashboard";
 }}