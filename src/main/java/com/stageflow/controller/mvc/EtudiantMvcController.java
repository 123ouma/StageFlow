
package com.stageflow.controller.mvc;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.dto.mvc.EtudiantForm;
import com.stageflow.entity.Etudiant;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ResourceNotFoundException;
import com.stageflow.service.IEtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantMvcController {

    private final IEtudiantService etudiantService;

    public EtudiantMvcController(
            IEtudiantService etudiantService) {

        this.etudiantService = etudiantService;
    }

    public record EtudiantRow(
            Long id,
            String nom,
            String prenom,
            String email,
            String matricule,
            String filiere,
            String niveau) {

        public String initiales() {
            return (prenom.substring(0, 1)
                + nom.substring(0, 1))
                .toUpperCase(Locale.ROOT);
        }

        public static EtudiantRow from(Etudiant e) {

            return new EtudiantRow(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getMatricule(),
                e.getFiliere(),
                e.getNiveau()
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

    // LISTE, RECHERCHE, FILTRES ET PAGINATION

    @GetMapping
    public String listEtudiants(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "")
            String filiere,

            @RequestParam(defaultValue = "")
            String niveau,

            @RequestParam(defaultValue = "0")
            int page,

            Model model,
            Authentication authentication) {

        prepareLayout(model, authentication);

        List<EtudiantRow> tous = etudiantService.findAll()
                .stream()
                .map(EtudiantRow::from)
                .sorted(Comparator
                    .comparing(EtudiantRow::nom,
                        String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(EtudiantRow::prenom))
                .toList();

        List<String> filieres = tous.stream()
                .map(EtudiantRow::filiere)
                .distinct()
                .sorted()
                .toList();

        List<String> niveaux = tous.stream()
                .map(EtudiantRow::niveau)
                .distinct()
                .sorted()
                .toList();

        model.addAttribute(
            "totalEtudiants", tous.size());

        model.addAttribute(
            "totalFilieres", filieres.size());

        model.addAttribute(
            "totalNiveaux", niveaux.size());

        String recherche = keyword.trim()
                .toLowerCase(Locale.ROOT);

        List<EtudiantRow> resultats = tous.stream()

            .filter(e -> (
                e.nom() + " "
                + e.prenom() + " "
                + e.prenom() + " "
                + e.nom() + " "
                + e.email() + " "
                + e.matricule())
                .toLowerCase(Locale.ROOT)
                .contains(recherche))

            .filter(e -> filiere.isBlank()
                || e.filiere().equals(filiere))

            .filter(e -> niveau.isBlank()
                || e.niveau().equals(niveau))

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
            "etudiants", resultats.subList(debut, fin));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", resultats.size());

        model.addAttribute(
            "debut", resultats.isEmpty() ? 0 : debut + 1);

        model.addAttribute("fin", fin);
        model.addAttribute("keyword", keyword);
        model.addAttribute("filiere", filiere);
        model.addAttribute("niveau", niveau);
        model.addAttribute("filieres", filieres);
        model.addAttribute("niveaux", niveaux);

        return "admin/etudiants/list";
    }

    // FORMULAIRE D'AJOUT

    @GetMapping("/nouveau")
    public String nouveau(
            Model model,
            Authentication authentication) {

        model.addAttribute("form", EtudiantForm.empty());

        return prepareForm(
            model, authentication, null);
    }

    // ENREGISTRER UN ETUDIANT

    @PostMapping("/ajouter")
    public String ajouter(

            @Valid @ModelAttribute("form")
            EtudiantForm form,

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

            etudiantService.create(form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Étudiant ajouté avec succès.");

            return "redirect:/admin/etudiants";

        } catch (BusinessException ex) {

            errors.reject(
                "business", ex.getMessage());

            return prepareForm(
                model, authentication, null);
        }
    }

    // FORMULAIRE DE MODIFICATION

    @GetMapping("/{id}/modifier")
    public String modifier(

            @PathVariable Long id,

            Model model,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            Etudiant e = etudiantService.findById(id);

            model.addAttribute(
                "form", EtudiantForm.fromEntity(e));

            return prepareForm(
                model, authentication, id);

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/etudiants";
        }
    }

    // ENREGISTRER LA MODIFICATION

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(

            @PathVariable Long id,

            @Valid @ModelAttribute("form")
            EtudiantForm form,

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

            etudiantService.update(id, form.toEntity());

            redirect.addFlashAttribute(
                "success",
                "Étudiant modifié avec succès.");

            return "redirect:/admin/etudiants";

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

            return "redirect:/admin/etudiants";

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

            etudiantService.delete(id);

            redirect.addFlashAttribute(
                "success",
                "Étudiant supprimé avec succès.");

        } catch (ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());

        } catch (BusinessException ex) {

            redirect.addFlashAttribute(
                "error", ex.getMessage());
        }

        return "redirect:/admin/etudiants";
    }

    private String prepareForm(
            Model model,
            Authentication authentication,
            Long id) {

        prepareLayout(model, authentication);

        model.addAttribute("etudiantId", id);
        model.addAttribute("edition", id != null);

        return "admin/etudiants/form";
    }

    private void verifierMotDePasse(
            EtudiantForm form,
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
                    java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {

            errors.rejectValue(
                "motDePasse",
                "length",
                "Utilisez au moins 8 caractères "
                + "et au maximum 72 octets.");
        }
    }
}
