package com.stageflow.controller.rest.contract;
import com.stageflow.dto.*;
import java.util.List;
/** À implémenter après validation des services communs. L'implémentation devra vérifier la
 * propriété du stage, l'affectation de l'enseignant et les transitions métier côté serveur. */
public interface InterruptionRestPort {
    List<DemandeInterruptionDTO> lister(RestActor actor);
    DemandeInterruptionDTO lire(RestActor actor, Long id);
    DemandeInterruptionDTO demander(RestActor actor, DemandeInterruptionRequest request);
    DemandeInterruptionDTO donnerAvis(RestActor actor, Long id, AvisInterruptionRequest request);
    DemandeInterruptionDTO decider(RestActor actor, Long id, DecisionInterruptionRequest request);
}
