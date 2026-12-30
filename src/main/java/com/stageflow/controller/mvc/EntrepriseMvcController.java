
package com.stageflow.controller.mvc;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.dto.mvc.EntrepriseForm;
import com.stageflow.entity.Entreprise;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ResourceNotFoundException;
import com.stageflow.service.IEntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseMvcController {

    private final IEntrepriseService entrepriseService;

    public EntrepriseMvcController(
            IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    public record EntrepriseRow(
            Long id,
            String nom,
            String adresse,
            String email,
            String telephone,
            int stages) {

        public String initiales() {
            String valeur = nom.trim();

            return valeur.substring(
                0, Math.min(2, valeur.length())
            ).toUpperCase(Locale.ROOT);
        }

        public String statut() {
            return stages > 0
                ? "Avec stages"
                : "Sans stage";
        }

        public static EntrepriseRow from(Entreprise e) {
            return new EntrepriseRow(
                e.getId(),
                e.getNom(),
                e.getAdresse(),
                e.getEmail(),
                e.getTelephone(),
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
    public String listEntreprises(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "")
            String statut,

            @RequestParam(defaultValue = "0")
            int page,

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<EntrepriseRow> tous =
            entrepriseService.findAll()
                .stream()
                .map(EntrepriseRow::from)
                .sorted(Comparator.comparing(
                    EntrepriseRow::nom,
                    String.CASE_INSENSITIVE_ORDER))
                .toList();

        model.addAttribute(
            "totalEntreprises", tous.size());

        model.addAttribute(
            "avecStages", tous.stream()
                .filter(e -> e.stages() > 0)
                .count());

        model.addAttribute(
            "sansStage", tous.stream()
                .filter(e -> e.stages() == 0)
                .count());

        model.addAttribute(
            "totalStages", tous.stream()
                .mapToInt(EntrepriseRow::stages)
                .sum());

        String recherche = keyword.trim()
            .toLowerCase(Locale.ROOT);

        List<EntrepriseRow> resultats = tous.stream()

            .filter(e -> (
                e.nom() + " "
                + texte(e.adresse()) + " "
                + texte(e.email()) + " "
                + texte(e.telephone()))
                .toLowerCase(Locale.ROOT)
                .contains(recherche))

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
            "entreprises",
            resultats.subList(debut, fin));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());

        model.addAttribute(
            "debut", resultats.isEmpty() ? 0 : debut + 1);

        model.addAttribute("fin", fin);
        model.addAttribute("keyword", keyword);
        model.addAttribute("statut", statut);

        return "admin/entreprises/list";
    }

    private static String texte(String valeur) {
        return valeur == null ? "" : valeur;
    }

    // FORMULAIRE AJOUT

    @GetMapping("/nouveau")
    public String nouveau(
            Model model,
            Authentication authentication) {

        model.addAttribute(
            "form", EntrepriseForm.empty());

        return prepareForm(
            model, authentication, null);
    }

    // AJOUT

    @PostMapping("/ajouter")
    public String ajouter(

            @Valid @ModelAttribute("form")
            EntrepriseForm form,

            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        if (errors.hasErrors()) {
            return prepareForm(
                model, authentication, null);
        }

        try {

            entrepriseService.create(form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Entreprise ajoutée avec succès.");

            return "redirect:/admin/entreprises";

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

            Entreprise e =
                entrepriseService.findById(id);

            model.addAttribute(
                "form", EntrepriseForm.fromEntity(e));

            return prepareForm(
                model, authentication, id);

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/entreprises";
        }
    }

    // MODIFICATION

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(

            @PathVariable Long id,

            @Valid @ModelAttribute("form")
            EntrepriseForm form,

            BindingResult errors,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        if (errors.hasErrors()) {
            return prepareForm(
                model, authentication, id);
        }

        try {

            entrepriseService.update(
                id, form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Entreprise modifiée avec succès.");

            return "redirect:/admin/entreprises";

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/entreprises";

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

            entrepriseService.delete(id);

            redirect.addFlashAttribute(
                "success",
                "Entreprise supprimée avec succès.");

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

        } catch (BusinessException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());
        }

        return "redirect:/admin/entreprises";
    }

    private String prepareForm(
            Model model,
            Authentication authentication,
            Long id) {

        prepareLayout(model, authentication);

        model.addAttribute("entrepriseId", id);
        model.addAttribute("edition", id != null);

        return "admin/entreprises/form";
    }
}
