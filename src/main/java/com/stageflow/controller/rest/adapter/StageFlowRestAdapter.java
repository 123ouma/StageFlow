package com.stageflow.controller.rest.adapter;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.stageflow.controller.rest.contract.RestActor;
import com.stageflow.controller.rest.contract.StageFlowRestPort;
import com.stageflow.dto.*;
import com.stageflow.entity.*;
import com.stageflow.enums.StatutProgression;
import com.stageflow.enums.StatutStage;
import com.stageflow.exception.BusinessException;
import com.stageflow.exception.ForbiddenOperationException;
import com.stageflow.security.ControleAcces;
import com.stageflow.service.*;

/**
 * Relie l'API REST aux services metier : conversion DTO / entites.
 * Les droits sont verifies par les services a partir de l'utilisateur
 * authentifie (ControleAcces), a chaque lecture et a chaque ecriture.
 */
@Component
@Transactional
public class StageFlowRestAdapter implements StageFlowRestPort {

    private final IEtudiantService etudiants;
    private final IEnseignantService enseignants;
    private final IEntrepriseService entreprises;
    private final IStageService stages;
    private final IReunionService reunions;
    private final IObservationService observations;
    private final IProgressionService progressions;
    private final ILivrableService livrables;
    private final ControleAcces acces;

    public StageFlowRestAdapter(
            IEtudiantService etudiants,
            IEnseignantService enseignants,
            IEntrepriseService entreprises,
            IStageService stages,
            IReunionService reunions,
            IObservationService observations,
            IProgressionService progressions,
            ILivrableService livrables,
            ControleAcces acces) {

        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.reunions = reunions;
        this.observations = observations;
        this.progressions = progressions;
        this.livrables = livrables;
        this.acces = acces;
    }

    // Etudiants : un enseignant ne voit que ceux qu'il encadre

    @Override
    @Transactional(readOnly = true)
    public List<EtudiantDTO> listerEtudiants(RestActor actor) {
        return etudiantsVisibles().stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EtudiantDTO lireEtudiant(RestActor actor, Long id) {

        if (acces.utilisateurConnecte() instanceof Administrateur) {
            return versDto(etudiants.findById(id));
        }

        return etudiantsVisibles().stream()
                .filter(e -> Objects.equals(e.getId(), id))
                .findFirst()
                .map(this::versDto)
                .orElseThrow(() -> new ForbiddenOperationException(
                        "Vous n'encadrez pas cet etudiant."));
    }

    @Override
    public EtudiantDTO creerEtudiant(
            RestActor actor, EtudiantRequest r) {
        return versDto(etudiants.create(versEntite(r)));
    }

    @Override
    public EtudiantDTO modifierEtudiant(
            RestActor actor, Long id, EtudiantRequest r) {
        return versDto(etudiants.update(id, versEntite(r)));
    }

    @Override
    public void supprimerEtudiant(RestActor actor, Long id) {
        etudiants.delete(id);
    }

    // Enseignants

    @Override
    @Transactional(readOnly = true)
    public List<EnseignantDTO> listerEnseignants(RestActor actor) {
        return enseignants.findAll().stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EnseignantDTO lireEnseignant(RestActor actor, Long id) {
        return versDto(enseignants.findById(id));
    }

    @Override
    public EnseignantDTO creerEnseignant(
            RestActor actor, EnseignantRequest r) {
        return versDto(enseignants.create(versEntite(r)));
    }

    @Override
    public EnseignantDTO modifierEnseignant(
            RestActor actor, Long id, EnseignantRequest r) {
        return versDto(enseignants.update(id, versEntite(r)));
    }

    @Override
    public void supprimerEnseignant(RestActor actor, Long id) {
        enseignants.delete(id);
    }

    // Entreprises

    @Override
    @Transactional(readOnly = true)
    public List<EntrepriseDTO> listerEntreprises(RestActor actor) {
        return entreprises.findAll().stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EntrepriseDTO lireEntreprise(RestActor actor, Long id) {
        return versDto(entreprises.findById(id));
    }

    @Override
    public EntrepriseDTO creerEntreprise(
            RestActor actor, EntrepriseRequest r) {
        return versDto(entreprises.create(versEntite(r)));
    }

    @Override
    public EntrepriseDTO modifierEntreprise(
            RestActor actor, Long id, EntrepriseRequest r) {
        return versDto(entreprises.update(id, versEntite(r)));
    }

    @Override
    public void supprimerEntreprise(RestActor actor, Long id) {
        entreprises.delete(id);
    }

    // Stages

    @Override
    @Transactional(readOnly = true)
    public List<StageDTO> listerStages(RestActor actor) {
        return stagesVisibles().stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StageDTO lireStage(RestActor actor, Long id) {
        return versDto(stages.findById(id));
    }

    @Override
    public StageDTO creerStage(RestActor actor, StageRequest r) {
        return versDto(stages.create(versEntite(r),
                r.etudiantId(), r.entrepriseId()));
    }

    @Override
    public StageDTO modifierStage(
            RestActor actor, Long id, StageRequest r) {

        Stage stage = stages.findById(id);

        if (!Objects.equals(stage.getEtudiant().getId(),
                r.etudiantId())) {

            throw new BusinessException(
                "L'etudiant d'un stage ne peut pas etre change.");
        }

        stage = stages.update(id, versEntite(r), r.entrepriseId());

        if (r.statut() != null) {
            stage = stages.changerStatut(
                    id, StatutStage.valueOf(r.statut()));
        }

        return versDto(stage);
    }

    @Override
    public void supprimerStage(RestActor actor, Long id) {
        stages.delete(id);
    }

    // L'encadrant est affecte au stage actif de l'etudiant

    @Override
    public void affecterEnseignant(
            RestActor actor, AffectationRequest r) {

        if (r.stageId() != null) {
            stages.affecterEncadrant(r.stageId(), r.enseignantId());
            return;
        }
        List<Stage> actifs = stages.findByEtudiant(r.etudiantId())
                .stream()
                .filter(s -> s.getStatut() == StatutStage.PLANIFIE
                          || s.getStatut() == StatutStage.EN_COURS)
                .toList();

        if (actifs.isEmpty()) {
            throw new BusinessException(
                "Cet etudiant n'a aucun stage planifie ou en cours.");
        }

        if (actifs.size() > 1) {
            throw new BusinessException(
                "Cet etudiant a plusieurs stages planifies ou en cours.");
        }

        stages.affecterEncadrant(
                actifs.get(0).getId(), r.enseignantId());
    }

    // Reunions

    @Override
    @Transactional(readOnly = true)
    public List<ReunionDTO> listerReunions(RestActor actor) {
        return parStage(reunions::findByStage).stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReunionDTO lireReunion(RestActor actor, Long id) {
        return versDto(reunions.findById(id));
    }

    @Override
    public ReunionDTO creerReunion(
            RestActor actor, ReunionRequest r) {
        return versDto(reunions.create(r.stageId(), versEntite(r)));
    }

    @Override
    public ReunionDTO modifierReunion(
            RestActor actor, Long id, ReunionRequest r) {

        verifierMemeStage(
                reunions.findById(id).getStage(), r.stageId());

        return versDto(reunions.update(id, versEntite(r)));
    }

    @Override
    public void supprimerReunion(RestActor actor, Long id) {
        reunions.delete(id);
    }

    // Observations

    @Override
    @Transactional(readOnly = true)
    public List<ObservationDTO> listerObservations(RestActor actor) {
        return parStage(observations::findByStage).stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ObservationDTO lireObservation(RestActor actor, Long id) {
        return versDto(observations.findById(id));
    }

    @Override
    public ObservationDTO creerObservation(
            RestActor actor, ObservationRequest r) {
        return versDto(observations.ajouterGenerale(
                r.stageId(), r.contenu(), r.recommandation()));
    }

    // Progressions

    @Override
    @Transactional(readOnly = true)
    public List<ProgressionDTO> listerProgressions(RestActor actor) {
        return parStage(progressions::findByStage).stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProgressionDTO lireProgression(RestActor actor, Long id) {
        return versDto(progressions.findById(id));
    }

    @Override
    public ProgressionDTO creerProgression(
            RestActor actor, ProgressionRequest r) {

        Progression p = new Progression();
        p.setTitre(r.titre());
        p.setPourcentage(r.pourcentage());
        p.setDescription(r.description());

        return versDto(progressions.declarer(r.stageId(), p));
    }

    @Override
    public ProgressionDTO validerProgression(
            RestActor actor, Long id) {
        return versDto(progressions.valider(id));
    }

    @Override
    public ProgressionDTO modifierProgression(RestActor actor, Long id, ProgressionRequest r) {
        verifierMemeStage(progressions.findById(id).getStage(), r.stageId());
        Progression p = new Progression();
        p.setTitre(r.titre());
        p.setDescription(r.description());
        p.setPourcentage(r.pourcentage());
        return versDto(progressions.modifier(id, p));
    }

    @Override
    public ProgressionDTO demanderCorrection(RestActor actor, Long id) {
        return versDto(progressions.demanderCorrection(id));
    }

    // Livrables

    @Override
    @Transactional(readOnly = true)
    public List<LivrableDTO> listerLivrables(RestActor actor) {
        return parStage(livrables::findByStage).stream()
                .map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LivrableDTO lireLivrable(RestActor actor, Long id) {
        return versDto(livrables.findById(id));
    }

    @Override
    public LivrableDTO creerLivrable(
            RestActor actor, LivrableRequest r) {
        return versDto(livrables.deposer(
                r.stageId(), versEntite(r)));
    }

    @Override
    public LivrableDTO modifierLivrable(
            RestActor actor, Long id, LivrableRequest r) {

        verifierMemeStage(
                livrables.findById(id).getStage(), r.stageId());

        return versDto(livrables.modifier(id, versEntite(r)));
    }

    @Override
    public void supprimerLivrable(RestActor actor, Long id) {
        livrables.supprimer(id);
    }

    // Statistiques

    @Override
    @Transactional(readOnly = true)
    public StatistiqueDTO statistiques(RestActor actor) {

        Map<String, Long> s = stages.getStatistiques();

        return new StatistiqueDTO(
                s.get("TOTAL_ETUDIANTS"),
                s.get("TOTAL_ENSEIGNANTS"),
                s.get("TOTAL_ENTREPRISES"),
                s.get("TOTAL_STAGES"),
                s.get(StatutStage.EN_COURS.name()),
                s.get(StatutStage.TERMINE.name()));
    }

    // Donnees visibles par l'utilisateur connecte

    private List<Stage> stagesVisibles() {

        Utilisateur u = acces.utilisateurConnecte();

        if (u instanceof Administrateur) {
            return stages.findAll();
        }

        if (u instanceof Enseignant) {
            return stages.findByEnseignant(u.getId());
        }

        return stages.findByEtudiant(u.getId());
    }

    private List<Etudiant> etudiantsVisibles() {

        if (acces.utilisateurConnecte() instanceof Administrateur) {
            return etudiants.findAll();
        }

        Map<Long, Etudiant> uniques = new LinkedHashMap<>();

        stagesVisibles().forEach(s -> uniques.putIfAbsent(
                s.getEtudiant().getId(), s.getEtudiant()));

        return List.copyOf(uniques.values());
    }

    private <T> List<T> parStage(Function<Long, List<T>> lecture) {
        return stagesVisibles().stream()
                .flatMap(s -> lecture.apply(s.getId()).stream())
                .toList();
    }

    private void verifierMemeStage(Stage actuel, Long demande) {

        if (!Objects.equals(actuel.getId(), demande)) {
            throw new BusinessException(
                "Le stage associe ne peut pas etre change.");
        }
    }

    // Requetes vers entites

    private Etudiant versEntite(EtudiantRequest r) {
        return new Etudiant(r.nom(), r.prenom(), r.email(),
                r.motDePasse(), r.matricule(),
                r.filiere(), r.niveau());
    }

    private Enseignant versEntite(EnseignantRequest r) {
        return new Enseignant(r.nom(), r.prenom(), r.email(),
                r.motDePasse(), r.specialite());
    }

    private Entreprise versEntite(EntrepriseRequest r) {
        return new Entreprise(r.nom(), r.adresse(),
                r.email(), r.telephone());
    }

    private Stage versEntite(StageRequest r) {
        return new Stage(r.sujet(), r.description(),
                r.dateDebut(), r.dateFin(), null, null);
    }

    private Reunion versEntite(ReunionRequest r) {
        Reunion reunion = new Reunion(
                r.dateHeure(), r.sujet(), null);
        reunion.setCompteRendu(r.compteRendu());
        return reunion;
    }

    private Livrable versEntite(LivrableRequest r) {
        Livrable livrable = new Livrable();
        livrable.setTitre(r.titre());
        livrable.setDescription(r.description());
        livrable.setLien(r.lien());
        return livrable;
    }

    // Entites vers DTO : le mot de passe n'est jamais expose

    private EtudiantDTO versDto(Etudiant e) {
        return new EtudiantDTO(e.getId(), e.getNom(), e.getPrenom(),
                e.getEmail(), e.getMatricule(),
                e.getFiliere(), e.getNiveau());
    }

    private EnseignantDTO versDto(Enseignant e) {
        return new EnseignantDTO(e.getId(), e.getNom(),
                e.getPrenom(), e.getEmail(), e.getSpecialite());
    }

    private EntrepriseDTO versDto(Entreprise e) {
        return new EntrepriseDTO(e.getId(), e.getNom(),
                e.getAdresse(), e.getEmail(), e.getTelephone());
    }

    private StageDTO versDto(Stage s) {

        Etudiant etudiant = s.getEtudiant();
        Enseignant enseignant = s.getEnseignant();
        Entreprise entreprise = s.getEntreprise();

        return new StageDTO(s.getId(), s.getSujet(),
                s.getDescription(), s.getDateDebut(),
                s.getDateFin(), s.getStatut().name(),
                etudiant.getId(),
                enseignant == null ? null : enseignant.getId(),
                entreprise.getId(),
                nomComplet(etudiant),
                enseignant == null ? null : nomComplet(enseignant),
                entreprise.getNom());
    }

    private String nomComplet(Utilisateur u) {
        return u.getPrenom() + " " + u.getNom();
    }

    private ReunionDTO versDto(Reunion r) {
        return new ReunionDTO(r.getId(), r.getStage().getId(),
                r.getDateHeure(), r.getObjet(), r.getCompteRendu());
    }

    private ObservationDTO versDto(Observation o) {
        return new ObservationDTO(o.getId(), o.getStage().getId(),
                o.getContenu(), o.getRecommandation(),
                o.getDateCreation());
    }

    private ProgressionDTO versDto(Progression p) {
        return new ProgressionDTO(p.getId(), p.getStage().getId(),
                p.getTitre(), p.getPourcentage(), p.getDescription(),
                p.getStatut() == StatutProgression.VALIDEE,
                p.getDateDeclaration(), p.getStatut().name());
    }

    private LivrableDTO versDto(Livrable l) {
        return new LivrableDTO(l.getId(), l.getStage().getId(),
                l.getTitre(), l.getLien(), l.getDescription(),
                l.getDateDepot());
    }
}
