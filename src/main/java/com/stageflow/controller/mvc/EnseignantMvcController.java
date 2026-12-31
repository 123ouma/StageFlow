
package com.stageflow.controller.mvc;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.dto.mvc.EnseignantForm;
import com.stageflow.entity.Enseignant;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ResourceNotFoundException;
import com.stageflow.service.IEnseignantService;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantMvcController {

    private final IEnseignantService enseignantService;

    public EnseignantMvcController(
            IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    public record EnseignantRow(
            Long id,
            String nom,
            String prenom,
            String email,
            String specialite,
            int stages) {

        public String initiales() {
            return (prenom.substring(0, 1)
                + nom.substring(0, 1))
                .toUpperCase(Locale.ROOT);
        }

        public String statut() {
            return stages > 0
                ? "Avec encadrement"
                : "Sans encadrement";
        }

        public static EnseignantRow from(Enseignant e) {
            return new EnseignantRow(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getSpecialite(),
                e.getStages().size()
            );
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

    // LISTE, RECHERCHE ET PAGINATION

    @GetMapping
    @Transactional(readOnly = true)
    public String listEnseignants(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "")
            String specialite,

            @RequestParam(defaultValue = "")
            String statut,

            @RequestParam(defaultValue = "0")
            int page,

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<EnseignantRow> tous =
            enseignantService.findAll()
                .stream()
                .map(EnseignantRow::from)
                .sorted(Comparator
                    .comparing(EnseignantRow::nom,
                        String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(EnseignantRow::prenom))
                .toList();

        List<String> specialites = tous.stream()
            .map(EnseignantRow::specialite)
            .distinct()
            .sorted()
            .toList();

        model.addAttribute(
            "totalEnseignants", tous.size());

        model.addAttribute(
            "avecEncadrement", tous.stream()
                .filter(e -> e.stages() > 0)
                .count());

        model.addAttribute(
            "sansEncadrement", tous.stream()
                .filter(e -> e.stages() == 0)
                .count());

        model.addAttribute(
            "totalStages", tous.stream()
                .mapToInt(EnseignantRow::stages)
                .sum());

        String recherche = keyword.trim()
            .toLowerCase(Locale.ROOT);

        List<EnseignantRow> resultats = tous.stream()

            .filter(e -> (
                e.nom() + " "
                + e.prenom() + " "
                + e.prenom() + " "
                + e.nom() + " "
                + e.email() + " "
                + e.specialite())
                .toLowerCase(Locale.ROOT)
                .contains(recherche))

            .filter(e -> specialite.isBlank()
                || e.specialite().equals(specialite))

            .filter(e -> statut.isBlank()
                || e.statut().equals(statut))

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
            "enseignants",
            resultats.subList(debut, fin));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());

        model.addAttribute(
            "debut", resultats.isEmpty() ? 0 : debut + 1);

        model.addAttribute("fin", fin);
        model.addAttribute("keyword", keyword);
        model.addAttribute("specialite", specialite);
        model.addAttribute("statut", statut);
        model.addAttribute("specialites", specialites);

        return "admin/enseignants/list";
    }

    // FORMULAIRE AJOUT

    @GetMapping("/nouveau")
    public String nouveau(
            Model model,
            Authentication authentication) {

        model.addAttribute(
            "form", EnseignantForm.empty());

        return prepareForm(
            model, authentication, null);
    }

    // AJOUT

    @PostMapping("/ajouter")
    public String ajouter(

            @Valid @ModelAttribute("form")
            EnseignantForm form,

            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        verifierMotDePasse(form, errors, true);

        if (errors.hasErrors()) {
            return prepareForm(
                model, authentication, null);
        }

        try {

            enseignantService.create(form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Enseignant ajouté avec succès.");

            return "redirect:/admin/enseignants";

        } catch (BusinessException ex) {

            errors.reject(
                "business", ex.getMessage());

            return prepareForm(
                model, authentication, null);
        }
    }

    // FORMULAIRE MODIFICATION

    @GetMapping("/{id}/modifier")
    public String modifier(

            @PathVariable Long id,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            Enseignant e =
                enseignantService.findById(id);

            model.addAttribute(
                "form", EnseignantForm.fromEntity(e));

            return prepareForm(
                model, authentication, id);

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/enseignants";
        }
    }

    // MODIFICATION

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(

            @PathVariable Long id,

            @Valid @ModelAttribute("form")
            EnseignantForm form,

            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        verifierMotDePasse(form, errors, false);

        if (errors.hasErrors()) {
            return prepareForm(
                model, authentication, id);
        }

        try {

            enseignantService.update(
                id, form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Enseignant modifié avec succès.");

            return "redirect:/admin/enseignants";

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/enseignants";

        } catch (BusinessException ex) {

            errors.reject(
                "business", ex.getMessage());

            return prepareForm(
                model, authentication, id);
        }
    }

    // SUPPRESSION

    @PostMapping("/{id}/supprimer")
    public String supprimer(

            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            enseignantService.delete(id);

            redirect.addFlashAttribute(
                "success",
                "Enseignant supprimé avec succès.");

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

        } catch (BusinessException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());
        }

        return "redirect:/admin/enseignants";
    }

    private String prepareForm(
            Model model,
            Authentication authentication,
            Long id) {

        prepareLayout(model, authentication);

        model.addAttribute("enseignantId", id);
        model.addAttribute("edition", id != null);

        return "admin/enseignants/form";
    }

    private void verifierMotDePasse(
            EnseignantForm form,
            BindingResult errors,
            boolean obligatoire) {

        String password = form.motDePasse();

        if (password == null || password.isBlank()) {

            if (obligatoire) {
                errors.rejectValue(
                    "motDePasse",
                    "required",
                    "Le mot de passe est obligatoire.");
            }

            return;
        }

        if (password.length() < 8
                || password.getBytes(
                    StandardCharsets.UTF_8
                ).length > 72) {

            errors.rejectValue(
                "motDePasse",
                "length",
                "Utilisez au moins 8 caractères "
                + "et au maximum 72 octets.");
        }
    }
}
