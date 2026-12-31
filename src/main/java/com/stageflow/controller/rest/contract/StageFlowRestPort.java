package com.stageflow.controller.rest.contract;
import com.stageflow.dto.*;
import java.util.List;
/** Contrat entre les contrôleurs REST et les services métier, implémenté par
 * StageFlowRestAdapter. L'adaptateur doit vérifier la propriété
 * et l'affectation à chaque lecture/écriture, à partir du RestActor authentifié. */
public interface StageFlowRestPort {
    List<EtudiantDTO> listerEtudiants(RestActor actor);
    EtudiantDTO lireEtudiant(RestActor actor, Long id);
    EtudiantDTO creerEtudiant(RestActor actor, EtudiantRequest request);
    EtudiantDTO modifierEtudiant(RestActor actor, Long id, EtudiantRequest request);
    void supprimerEtudiant(RestActor actor, Long id);
    List<EnseignantDTO> listerEnseignants(RestActor actor);
    EnseignantDTO lireEnseignant(RestActor actor, Long id);
    EnseignantDTO creerEnseignant(RestActor actor, EnseignantRequest request);
    EnseignantDTO modifierEnseignant(RestActor actor, Long id, EnseignantRequest request);
    void supprimerEnseignant(RestActor actor, Long id);
    List<EntrepriseDTO> listerEntreprises(RestActor actor);
    EntrepriseDTO lireEntreprise(RestActor actor, Long id);
    EntrepriseDTO creerEntreprise(RestActor actor, EntrepriseRequest request);
    EntrepriseDTO modifierEntreprise(RestActor actor, Long id, EntrepriseRequest request);
    void supprimerEntreprise(RestActor actor, Long id);
    List<StageDTO> listerStages(RestActor actor);
    StageDTO lireStage(RestActor actor, Long id);
    StageDTO creerStage(RestActor actor, StageRequest request);
    StageDTO modifierStage(RestActor actor, Long id, StageRequest request);
    void supprimerStage(RestActor actor, Long id);
    void affecterEnseignant(RestActor actor, AffectationRequest request);
    List<ReunionDTO> listerReunions(RestActor actor);
    ReunionDTO lireReunion(RestActor actor, Long id);
    ReunionDTO creerReunion(RestActor actor, ReunionRequest request);
    ReunionDTO modifierReunion(RestActor actor, Long id, ReunionRequest request);
    void supprimerReunion(RestActor actor, Long id);
    List<ObservationDTO> listerObservations(RestActor actor);
    ObservationDTO lireObservation(RestActor actor, Long id);
    ObservationDTO creerObservation(RestActor actor, ObservationRequest request);
    List<ProgressionDTO> listerProgressions(RestActor actor);
    ProgressionDTO lireProgression(RestActor actor, Long id);
    ProgressionDTO creerProgression(RestActor actor, ProgressionRequest request);
    ProgressionDTO validerProgression(RestActor actor, Long id);
    ProgressionDTO modifierProgression(RestActor actor, Long id, ProgressionRequest request);
    ProgressionDTO demanderCorrection(RestActor actor, Long id);
    List<LivrableDTO> listerLivrables(RestActor actor);
    LivrableDTO lireLivrable(RestActor actor, Long id);
    LivrableDTO creerLivrable(RestActor actor, LivrableRequest request);
    LivrableDTO modifierLivrable(RestActor actor, Long id, LivrableRequest request);
    void supprimerLivrable(RestActor actor, Long id);
    StatistiqueDTO statistiques(RestActor actor);
}
