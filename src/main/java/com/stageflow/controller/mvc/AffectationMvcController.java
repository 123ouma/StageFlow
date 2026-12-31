
package com.stageflow.controller.mvc;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Comparator;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.dto.mvc.AffectationForm;
import com.stageflow.entity.Stage;
import com.stageflow.entity.Enseignant;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ResourceNotFoundException;
import com.stageflow.service.IStageService;
import com.stageflow.service.IEnseignantService;

@Controller
@RequestMapping("/admin/affectations")
public class AffectationMvcController {

    private final IStageService stageService;
    private final IEnseignantService enseignantService;

    public AffectationMvcController(
            IStageService stageService,
            IEnseignantService enseignantService) {

        this.stageService = stageService;
        this.enseignantService = enseignantService;
    }

    // DTO AFFICHAGE

    public record AffectationRow(
        Long id,
        String etudiant,
        String filiere,
        Long enseignantId,
        String encadreur,
        String sujet,
        String entreprise,
        String statutStage
    ) {

        public static AffectationRow from(Stage s) {

            Enseignant e = s.getEnseignant();

            return new AffectationRow(

                s.getId(),

                s.getEtudiant().getPrenom()
                    + " " + s.getEtudiant().getNom(),

                s.getEtudiant().getFiliere(),

                e == null ? null : e.getId(),

                e == null
                    ? "Non affecté"
                    : e.getPrenom() + " " + e.getNom(),

                s.getSujet(),

                s.getEntreprise().getNom(),

                switch (s.getStatut()) {
                    case PLANIFIE -> "Planifié";
                    case EN_COURS -> "En cours";
                    case TERMINE -> "Terminé";
                    case ANNULE -> "Annulé";
                }
            );
        }

        public boolean affectee() {
            return enseignantId != null;
        }

        public String statut() {
            return affectee()
                ? "Affectée"
                : "Non affectée";
        }

        public String initiales() {

            String[] mots = etudiant.trim().split("\\s+");

            return (mots[0].substring(0, 1)
                + mots[mots.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
        }
    }

    public record EnseignantOption(
        Long id,
        String nom,
        String specialite,
        long nombreStages
    ) {

        public String label() {

            return nom + " — "
                + (specialite == null
                    ? "Spécialité non renseignée"
                    : specialite)
                + " (" + nombreStages + " stage(s))";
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

    private List<EnseignantOption> enseignants(
            List<Stage> stages) {

        return enseignantService.findAll()
            .stream()

            .map(e -> new EnseignantOption(

                e.getId(),

                e.getPrenom() + " " + e.getNom(),

                e.getSpecialite(),

                stages.stream()
                    .filter(s -> s.getEnseignant() != null)
                    .filter(s -> Objects.equals(
                        s.getEnseignant().getId(),
                        e.getId()))
                    .count()
            ))

            .sorted(Comparator.comparing(
                EnseignantOption::nom,
                String.CASE_INSENSITIVE_ORDER))

            .toList();
    }

    // LISTE DES AFFECTATIONS

    @GetMapping
    @Transactional(readOnly = true)
    public String listAffectations(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(required = false)
            Long enseignantId,

            @RequestParam(defaultValue = "")
            String statut,

            @RequestParam(defaultValue = "0")
            int page,

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<Stage> stages = stageService.findAll();

        List<AffectationRow> tous = stages.stream()
            .map(AffectationRow::from)
            .sorted((a, b) -> b.id().compareTo(a.id()))
            .toList();

        List<EnseignantOption> enseignants =
            enseignants(stages);

        model.addAttribute(
            "totalAffectations", tous.size());

        model.addAttribute(
            "affectees", tous.stream()
                .filter(AffectationRow::affectee)
                .count());

        model.addAttribute(
            "nonAffectees", tous.stream()
                .filter(a -> !a.affectee())
                .count());

        model.addAttribute(
            "encadreursActifs", enseignants.stream()
                .filter(e -> e.nombreStages() > 0)
                .count());

        String recherche = keyword.trim()
            .toLowerCase(Locale.ROOT);

        List<AffectationRow> resultats = tous.stream()

            .filter(a -> (
                a.etudiant() + " "
                + a.encadreur() + " "
                + a.sujet() + " "
                + a.entreprise() + " "
                + a.filiere()
            ).toLowerCase(Locale.ROOT)
             .contains(recherche))

            .filter(a -> enseignantId == null
                || Objects.equals(
                    a.enseignantId(), enseignantId))

            .filter(a -> statut.isBlank()
                || a.statut().equals(statut))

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
            "affectations",
            resultats.subList(debut, fin));

        model.addAttribute("enseignants", enseignants);
        model.addAttribute("keyword", keyword);
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("statut", statut);

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());

        model.addAttribute(
            "debut", resultats.isEmpty() ? 0 : debut + 1);

        model.addAttribute("fin", fin);

        return "admin/affectations/list";
    }

    // NOUVELLE AFFECTATION

    @GetMapping("/nouveau")
    @Transactional(readOnly = true)
    public String nouveau(

            Model model,
            Authentication authentication) {

        model.addAttribute(
            "form", AffectationForm.empty());

        return prepareForm(model, authentication);
    }

    // REAFFECTATION OU AFFECTATION DIRECTE

    @GetMapping("/{id}/modifier")
    @Transactional(readOnly = true)
    public String modifier(

            @PathVariable Long id,
            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            Stage stage = stageService.findById(id);

            Long enseignantId =
                stage.getEnseignant() == null
                    ? null
                    : stage.getEnseignant().getId();

            model.addAttribute(
                "form",
                new AffectationForm(id, enseignantId));

            return prepareForm(model, authentication);

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/affectations";
        }
    }

    // ENREGISTREMENT

    @PostMapping("/enregistrer")
    public String enregistrer(

            @Valid @ModelAttribute("form")
            AffectationForm form,

            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        if (errors.hasErrors()) {
            return prepareForm(model, authentication);
        }

        try {

            stageService.affecterEncadrant(
                form.stageId(),
                form.enseignantId());

            redirect.addFlashAttribute(
                "success",
                "Affectation enregistrée avec succès.");

            return "redirect:/admin/affectations";

        } catch (BusinessException
                | ResourceNotFoundException ex) {

            errors.reject(
                "business", ex.getMessage());

            return prepareForm(model, authentication);
        }
    }

    // PREPARATION FORMULAIRE

    private String prepareForm(

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<Stage> stages = stageService.findAll();

        model.addAttribute(
            "stages", stages.stream()
                .map(AffectationRow::from)
                .toList());

        model.addAttribute(
            "enseignants", enseignants(stages));

        return "admin/affectations/form";
    }
}
