
package com.stageflow.controller.mvc;

import java.util.List;
import java.util.Locale;
import java.time.format.DateTimeFormatter;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.dto.mvc.StageForm;
import com.stageflow.entity.Stage;
import com.stageflow.enums.StatutStage;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ResourceNotFoundException;
import com.stageflow.service.IStageService;
import com.stageflow.service.IEtudiantService;
import com.stageflow.service.IEntrepriseService;

@Controller
@RequestMapping("/admin/stages")
public class StageMvcController {

    private final IStageService stageService;
    private final IEtudiantService etudiantService;
    private final IEntrepriseService entrepriseService;

    private static final DateTimeFormatter FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public StageMvcController(
            IStageService stageService,
            IEtudiantService etudiantService,
            IEntrepriseService entrepriseService) {

        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
    }

    // DTO POUR L'AFFICHAGE

    public record StageRow(
        Long id,
        String sujet,
        String description,
        String etudiant,
        String entreprise,
        String encadreur,
        String dateDebut,
        String dateFin,
        StatutStage statut,
        boolean supprimable
    ) {

        public static StageRow from(Stage s) {

            return new StageRow(
                s.getId(),
                s.getSujet(),
                s.getDescription(),
                s.getEtudiant().getPrenom() + " "
                    + s.getEtudiant().getNom(),
                s.getEntreprise().getNom(),

                s.getEnseignant() == null
                    ? "Non affecté"
                    : s.getEnseignant().getPrenom()
                        + " " + s.getEnseignant().getNom(),

                s.getDateDebut().format(FORMAT),
                s.getDateFin().format(FORMAT),
                s.getStatut(),

                s.getReunions().isEmpty()
                    && s.getProgressions().isEmpty()
                    && s.getLivrables().isEmpty()
                    && s.getObservations().isEmpty()
            );
        }

        public String statutLabel() {

            return switch (statut) {
                case PLANIFIE -> "Planifié";
                case EN_COURS -> "En cours";
                case TERMINE -> "Terminé";
                case ANNULE -> "Annulé";
            };
        }

        public String statutClass() {

            return switch (statut) {
                case PLANIFIE -> "status-orange";
                case EN_COURS -> "status-green";
                case TERMINE -> "status-blue";
                case ANNULE -> "status-red";
            };
        }

        public List<StatutStage> transitions() {

            return switch (statut) {

                case PLANIFIE -> List.of(
                    StatutStage.EN_COURS,
                    StatutStage.ANNULE);

                case EN_COURS -> List.of(
                    StatutStage.TERMINE,
                    StatutStage.ANNULE);

                case TERMINE, ANNULE -> List.of();
            };
        }
    }

    private void prepareLayout(
            Model model,
            Authentication authentication) {

        model.addAttribute(
            "username", authentication.getName());

        model.addAttribute(
            "role", "Administrateur");
    }

    // LISTE, STATISTIQUES, RECHERCHE ET PAGINATION

    @GetMapping
    @Transactional(readOnly = true)
    public String listStages(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "")
            String statut,

            @RequestParam(defaultValue = "0")
            int page,

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<StageRow> tous = stageService.findAll()
            .stream()
            .map(StageRow::from)
            .sorted((a, b) -> b.id().compareTo(a.id()))
            .toList();

        model.addAttribute("totalStages", tous.size());

        model.addAttribute("planifies", tous.stream()
            .filter(s -> s.statut() == StatutStage.PLANIFIE)
            .count());

        model.addAttribute("enCours", tous.stream()
            .filter(s -> s.statut() == StatutStage.EN_COURS)
            .count());

        model.addAttribute("termines", tous.stream()
            .filter(s -> s.statut() == StatutStage.TERMINE)
            .count());

        model.addAttribute("annules", tous.stream()
            .filter(s -> s.statut() == StatutStage.ANNULE)
            .count());

        String recherche =
            keyword.trim().toLowerCase(Locale.ROOT);

        List<StageRow> resultats = tous.stream()

            .filter(s -> (
                s.sujet() + " "
                + s.etudiant() + " "
                + s.entreprise() + " "
                + s.encadreur()
            ).toLowerCase(Locale.ROOT)
             .contains(recherche))

            .filter(s -> statut.isBlank()
                || s.statut().name().equals(statut))

            .toList();

        int size = 5;

        int totalPages = (int) Math.ceil(
            (double) resultats.size() / size);

        page = Math.max(0, Math.min(
            page, Math.max(0, totalPages - 1)));

        int debut = page * size;

        int fin = Math.min(
            debut + size, resultats.size());

        model.addAttribute(
            "stages", resultats.subList(debut, fin));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());
        model.addAttribute("debut",
            resultats.isEmpty() ? 0 : debut + 1);
        model.addAttribute("fin", fin);
        model.addAttribute("keyword", keyword);
        model.addAttribute("statut", statut);

        return "admin/stages/list";
    }

    // FORMULAIRE D'AJOUT

    @GetMapping("/nouveau")
    public String nouveau(
            Model model,
            Authentication authentication) {

        model.addAttribute("form", StageForm.empty());

        return prepareForm(model, authentication, null);
    }

    // CREATION

    @PostMapping("/ajouter")
    public String ajouter(

            @Valid @ModelAttribute("form") StageForm form,
            BindingResult errors,
            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        verifierDates(form, errors);

        if (errors.hasErrors()) {
            return prepareForm(model, authentication, null);
        }

        try {

            stageService.create(
                form.toEntity(),
                form.etudiantId(),
                form.entrepriseId());

            redirect.addFlashAttribute(
                "success", "Stage créé avec succès.");

            return "redirect:/admin/stages";

        } catch (BusinessException
                | ResourceNotFoundException ex) {

            errors.reject("business", ex.getMessage());

            return prepareForm(model, authentication, null);
        }
    }

    // FORMULAIRE DE MODIFICATION

    @GetMapping("/{id}/modifier")
    @Transactional(readOnly = true)
    public String modifier(

            @PathVariable Long id,
            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            Stage stage = stageService.findById(id);

            model.addAttribute(
                "form", StageForm.fromEntity(stage));

            return prepareForm(model, authentication, id);

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/stages";
        }
    }

    // MODIFICATION

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(

            @PathVariable Long id,

            @Valid @ModelAttribute("form") StageForm form,
            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        verifierDates(form, errors);

        if (errors.hasErrors()) {
            return prepareForm(model, authentication, id);
        }

        try {

            stageService.update(
                id,
                form.toEntity(),
                form.entrepriseId());

            redirect.addFlashAttribute(
                "success", "Stage modifié avec succès.");

            return "redirect:/admin/stages";

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/stages";

        } catch (BusinessException ex) {

            errors.reject("business", ex.getMessage());

            return prepareForm(model, authentication, id);
        }
    }

    // CHANGEMENT DE STATUT

    @PostMapping("/{id}/statut")
    public String changerStatut(

            @PathVariable Long id,
            @RequestParam StatutStage statut,
            RedirectAttributes redirect) {

        try {

            stageService.changerStatut(id, statut);

            redirect.addFlashAttribute(
                "success", "Statut modifié avec succès.");

        } catch (BusinessException
                | ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());
        }

        return "redirect:/admin/stages";
    }

    // SUPPRESSION

    @PostMapping("/{id}/supprimer")
    public String supprimer(

            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            stageService.delete(id);

            redirect.addFlashAttribute(
                "success", "Stage supprimé avec succès.");

        } catch (BusinessException
                | ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());
        }

        return "redirect:/admin/stages";
    }

    // VALIDATION DES DATES

    private void verifierDates(
            StageForm form,
            BindingResult errors) {

        if (form.dateDebut() != null
                && form.dateFin() != null
                && form.dateFin().isBefore(form.dateDebut())) {

            errors.rejectValue(
                "dateFin",
                "date.invalide",
                "La date de fin doit être postérieure "
                    + "ou égale à la date de début.");
        }
    }

    // PREPARATION DU FORMULAIRE

    private String prepareForm(

            Model model,
            Authentication authentication,
            Long id) {

        prepareLayout(model, authentication);

        model.addAttribute(
            "etudiants", etudiantService.findAll());

        model.addAttribute(
            "entreprises", entrepriseService.findAll());

        model.addAttribute("stageId", id);
        model.addAttribute("edition", id != null);

        return "admin/stages/form";
    }
}
