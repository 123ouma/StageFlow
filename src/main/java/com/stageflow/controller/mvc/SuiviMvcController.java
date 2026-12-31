package com.stageflow.controller.mvc;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stageflow.entity.*;
import com.stageflow.enums.StatutProgression;
import com.stageflow.exception.*;
import com.stageflow.service.*;

@Controller
@RequestMapping("/{espace:enseignant|etudiant}/suivi")
public class SuiviMvcController {

    private final IUtilisateurService utilisateurs;
    private final IStageService stages;
    private final IReunionService reunions;
    private final IProgressionService progressions;
    private final ILivrableService livrables;
    private final IObservationService observations;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public SuiviMvcController(IUtilisateurService utilisateurs, IStageService stages,
            IReunionService reunions, IProgressionService progressions,
            ILivrableService livrables, IObservationService observations) {
        this.utilisateurs = utilisateurs;
        this.stages = stages;
        this.reunions = reunions;
        this.progressions = progressions;
        this.livrables = livrables;
        this.observations = observations;
    }

    private Utilisateur utilisateur(String espace) {
        Utilisateur u = utilisateurs.getUtilisateurConnecte();
        if (("enseignant".equals(espace) && u instanceof Enseignant)
                || ("etudiant".equals(espace) && u instanceof Etudiant)) {
            return u;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private void verifierRole(String espace, boolean enseignant) {
        Utilisateur u = utilisateur(espace);
        if (enseignant != (u instanceof Enseignant)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    public record StageVue(Long id, String sujet, String description, String etudiant,
            String email, String matricule, String filiere, String niveau, String entreprise,
            String encadrant, String debut, String fin, String statut) {
        static StageVue from(Stage s) {
            Etudiant e = s.getEtudiant();
            return new StageVue(s.getId(), s.getSujet(), s.getDescription(), nom(e), e.getEmail(),
                    e.getMatricule(), e.getFiliere(), e.getNiveau(),
                    s.getEntreprise() == null ? "—" : s.getEntreprise().getNom(),
                    s.getEnseignant() == null ? "Non affecté" : nom(s.getEnseignant()),
                    s.getDateDebut() == null ? "—" : s.getDateDebut().format(DATE),
                    s.getDateFin() == null ? "—" : s.getDateFin().format(DATE),
                    s.getStatut().name());
        }
    }

    public record ReunionVue(Long id, String objet, String date, String dateInput, String compteRendu) {
        static ReunionVue from(Reunion r) {
            return new ReunionVue(r.getId(), r.getObjet(), r.getDateHeure().format(HEURE),
                    r.getDateHeure().format(INPUT), r.getCompteRendu());
        }
    }

    public record ProgressionVue(Long id, String titre, String description, Integer pourcentage,
            String date, String statut, boolean modifiable, boolean enAttente) {
        static ProgressionVue from(Progression p) {
            return new ProgressionVue(p.getId(), p.getTitre(), p.getDescription(), p.getPourcentage(),
                    SuiviMvcController.date(p.getDateDeclaration()), p.getStatut().name(),
                    p.getStatut() != StatutProgression.VALIDEE,
                    p.getStatut() == StatutProgression.EN_ATTENTE);
        }
    }

    public record LivrableVue(Long id, String titre, String description, String lien,
            String date, String progression, Long progressionId, boolean modifiable, boolean supprimable) {
        static LivrableVue from(Livrable l) {
            Progression p = l.getProgression();
            boolean modifiable = p == null || p.getStatut() != StatutProgression.VALIDEE;
            return new LivrableVue(l.getId(), l.getTitre(), l.getDescription(), lienSur(l.getLien()),
                    SuiviMvcController.date(l.getDateDepot()), p == null ? "Livrable général" : p.getTitre(),
                    p == null ? null : p.getId(), modifiable,
                    modifiable && l.getObservations().isEmpty());
        }
    }

    public record ObservationVue(Long id, String contenu, String recommandation, String auteur,
            String date, String cible) {
        static ObservationVue from(Observation o) {
            String cible = o.getLivrable() != null ? "Livrable : " + o.getLivrable().getTitre()
                    : o.getProgression() != null ? "Progression : " + o.getProgression().getTitre()
                    : "Stage";
            return new ObservationVue(o.getId(), o.getContenu(), o.getRecommandation(),
                    nom(o.getEnseignant()), SuiviMvcController.date(o.getDateCreation()), cible);
        }
    }

    private static String nom(Utilisateur u) {
        return u == null ? "—" : u.getPrenom() + " " + u.getNom();
    }

    private static String date(LocalDateTime d) {
        return d == null ? "—" : d.format(HEURE);
    }

    private static String lienSur(String lien) {
        if (lien == null || lien.isBlank()) return null;
        try {
            URI uri = URI.create(lien.trim());
            if (uri.getHost() != null && ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))) return uri.toString();
        } catch (IllegalArgumentException ignored) {}
        return null;
    }

    @GetMapping("/{module:stages|etudiants|reunions|progressions|livrables|observations}")
    @Transactional(readOnly = true)
    public String page(@PathVariable("espace") String espace, @PathVariable("module") String module,
            @RequestParam(name = "stageId", required = false) Long stageId, Model model) {
        Utilisateur u = utilisateur(espace);
        boolean enseignant = u instanceof Enseignant;
        if ("etudiants".equals(module) && !enseignant) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        List<StageVue> liste = (enseignant ? stages.findByEnseignant(u.getId()) : stages.findByEtudiant(u.getId()))
                .stream().map(StageVue::from).sorted(Comparator.comparing(StageVue::id).reversed()).toList();

        if (stageId != null && liste.stream().noneMatch(s -> Objects.equals(s.id(), stageId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        StageVue selection = liste.stream().filter(s -> stageId == null || Objects.equals(s.id(), stageId))
                .findFirst().orElse(null);

        model.addAttribute("username", u.getEmail());
        model.addAttribute("role", enseignant ? "Enseignant" : "Étudiant");
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("espace", espace);
        model.addAttribute("module", module);
        model.addAttribute("stages", liste);
        model.addAttribute("selection", selection);
        model.addAttribute("titre", switch (module) {
            case "stages" -> enseignant ? "Mes stages" : "Mon stage";
            case "etudiants" -> "Mes étudiants";
            case "reunions" -> "Réunions";
            case "progressions" -> "Progression";
            case "livrables" -> "Livrables";
            default -> "Observations";
        });

        if (selection != null) {
            Long id = selection.id();
            if ("reunions".equals(module)) {
                model.addAttribute("reunions", reunions.findByStage(id).stream()
                        .sorted(Comparator.comparing(Reunion::getDateHeure).reversed()).map(ReunionVue::from).toList());
            }
            if ("progressions".equals(module) || "livrables".equals(module) || "observations".equals(module)) {
                model.addAttribute("progressions", progressions.findByStage(id).stream()
                        .sorted(Comparator.comparing(Progression::getId).reversed()).map(ProgressionVue::from).toList());
            }
            if ("livrables".equals(module) || "observations".equals(module)) {
                model.addAttribute("livrables", livrables.findByStage(id).stream()
                        .sorted(Comparator.comparing(Livrable::getId).reversed()).map(LivrableVue::from).toList());
            }
            if ("observations".equals(module)) {
                model.addAttribute("observations", observations.findByStage(id).stream()
                        .sorted(Comparator.comparing(Observation::getId).reversed()).map(ObservationVue::from).toList());
            }
        }
        return "suivi/index";
    }

    // Les mutations métier sont confiées aux services (contrôles de propriété inclus).
    private String action(String espace, String module, Long stageId, RedirectAttributes flash, Runnable work) {
        utilisateur(espace);
        // Le stage de retour doit également appartenir à l'utilisateur.
        stages.findById(stageId);
        try {
            work.run();
            flash.addFlashAttribute("success", "Modification enregistrée.");
        } catch (BusinessException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/" + espace + "/suivi/" + module + "?stageId=" + stageId;
    }

    private static String requis(String valeur, int max, String champ) {
        if (valeur == null || valeur.isBlank() || valeur.trim().length() > max)
            throw new BusinessException(champ + " : renseignement obligatoire, maximum " + max + " caractères.");
        return valeur.trim();
    }

    private static String facultatif(String valeur, int max, String champ) {
        if (valeur == null || valeur.isBlank()) return null;
        if (valeur.trim().length() > max)
            throw new BusinessException(champ + " : maximum " + max + " caractères.");
        return valeur.trim();
    }

    @PostMapping("/reunions/enregistrer")
    public String reunion(@PathVariable("espace") String espace,
            @RequestParam("stageId") Long stageId, @RequestParam(name="id", required=false) Long id,
            @RequestParam("objet") String objet, @RequestParam("dateHeure") String dateHeure,
            @RequestParam(name="compteRendu", required=false) String compteRendu, RedirectAttributes flash) {
        verifierRole(espace, true);
        return action(espace, "reunions", stageId, flash, () -> {
            Reunion r = new Reunion();
            r.setObjet(requis(objet, 255, "Objet"));
            r.setCompteRendu(facultatif(compteRendu, 3000, "Compte rendu"));
            try { r.setDateHeure(LocalDateTime.parse(dateHeure)); }
            catch (java.time.format.DateTimeParseException ex) { throw new BusinessException("Date invalide."); }
            if (id == null) reunions.create(stageId, r); else reunions.update(id, r);
        });
    }

    @PostMapping("/reunions/{id}/supprimer")
    public String supprimerReunion(@PathVariable("espace") String espace, @PathVariable("id") Long id,
            @RequestParam("stageId") Long stageId, RedirectAttributes flash) {
        verifierRole(espace, true);
        return action(espace, "reunions", stageId, flash, () -> reunions.delete(id));
    }

    @PostMapping("/progressions/enregistrer")
    public String progression(@PathVariable("espace") String espace,
            @RequestParam("stageId") Long stageId, @RequestParam(name="id", required=false) Long id,
            @RequestParam("titre") String titre, @RequestParam("description") String description,
            @RequestParam(name="pourcentage", required=false) Integer pourcentage, RedirectAttributes flash) {
        verifierRole(espace, false);
        return action(espace, "progressions", stageId, flash, () -> {
            Progression p = new Progression();
            p.setTitre(requis(titre, 255, "Titre"));
            p.setDescription(requis(description, 3000, "Description"));
            p.setPourcentage(pourcentage);
            if (id == null) progressions.declarer(stageId, p); else progressions.modifier(id, p);
        });
    }

    @PostMapping("/progressions/{id}/{decision:valider|corriger}")
    public String decision(@PathVariable("espace") String espace, @PathVariable("id") Long id,
            @PathVariable("decision") String decision, @RequestParam("stageId") Long stageId,
            RedirectAttributes flash) {
        verifierRole(espace, true);
        return action(espace, "progressions", stageId, flash, () -> {
            if ("valider".equals(decision)) progressions.valider(id);
            else progressions.demanderCorrection(id);
        });
    }

    @PostMapping("/livrables/enregistrer")
    public String livrable(@PathVariable("espace") String espace,
            @RequestParam("stageId") Long stageId, @RequestParam(name="id", required=false) Long id,
            @RequestParam("titre") String titre, @RequestParam(name="description", required=false) String description,
            @RequestParam(name="lien", required=false) String lien,
            @RequestParam(name="progressionId", required=false) Long progressionId, RedirectAttributes flash) {
        verifierRole(espace, false);
        return action(espace, "livrables", stageId, flash, () -> {
            Livrable l = new Livrable();
            l.setTitre(requis(titre, 255, "Titre"));
            l.setDescription(facultatif(description, 2000, "Description"));
            l.setLien(facultatif(lien, 2048, "Lien"));
            if (id == null) livrables.deposer(stageId, progressionId, l); else livrables.modifier(id, l);
        });
    }

    @PostMapping("/livrables/{id}/associer")
    public String associer(@PathVariable("espace") String espace, @PathVariable("id") Long id,
            @RequestParam("stageId") Long stageId, @RequestParam("progressionId") Long progressionId,
            RedirectAttributes flash) {
        verifierRole(espace, false);
        return action(espace, "livrables", stageId, flash,
                () -> livrables.associerProgression(id, progressionId));
    }

    @PostMapping("/livrables/{id}/supprimer")
    public String supprimerLivrable(@PathVariable("espace") String espace, @PathVariable("id") Long id,
            @RequestParam("stageId") Long stageId, RedirectAttributes flash) {
        verifierRole(espace, false);
        return action(espace, "livrables", stageId, flash, () -> livrables.supprimer(id));
    }

    @PostMapping("/observations/ajouter")
    public String observation(@PathVariable("espace") String espace,
            @RequestParam("stageId") Long stageId, @RequestParam("contenu") String contenu,
            @RequestParam(name="recommandation", required=false) String recommandation,
            @RequestParam(name="livrableId", required=false) Long livrableId,
            @RequestParam(name="progressionId", required=false) Long progressionId, RedirectAttributes flash) {
        verifierRole(espace, true);
        return action(espace, "observations", stageId, flash, () -> {
            String c = requis(contenu, 3000, "Observation");
            String r = facultatif(recommandation, 3000, "Recommandation");
            if (livrableId != null && progressionId != null)
                throw new BusinessException("Sélectionnez une seule cible.");
            if (r != null && (livrableId != null || progressionId != null))
                throw new BusinessException("La recommandation est réservée aux observations générales.");
            if (livrableId != null) observations.ajouterSurLivrable(livrableId, c);
            else if (progressionId != null) observations.ajouterSurProgression(progressionId, c);
            else observations.ajouterGenerale(stageId, c, r);
        });
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<String> interdit(ForbiddenOperationException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Accès interdit.");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> introuvable(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ressource introuvable.");
    }
}
