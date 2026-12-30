package com.stageflow.service;

import java.util.List;

import com.stageflow.entity.Livrable;

public interface ILivrableService {

    // Consulter tous les livrables du stage
    List<Livrable> findByStage(Long stageId);

    // Consulter les livrables d'une progression
    List<Livrable> findByProgression(Long progressionId);

    // Consulter les livrables generaux du stage
    List<Livrable> findGenerauxByStage(Long stageId);

    // Deposer un livrable general
    Livrable deposer(Long stageId, Livrable livrable);

    // Deposer un livrable avec progression facultative
    Livrable deposer(Long stageId, Long progressionId,
                     Livrable livrable);
    
    //permettra d'associer un livrable déjà publié à une progression créée ultérieurement
    Livrable associerProgression(
            Long livrableId,
            Long progressionId);

    // Consulter un livrable
    Livrable findById(Long id);

    // Modifier le titre, la description et le lien
    Livrable modifier(Long id, Livrable livrable);

    // Supprimer un livrable non commente
    void supprimer(Long id);
}
