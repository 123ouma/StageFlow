package com.stageflow.service;

import java.util.List;
import java.util.Map;

import com.stageflow.entity.Stage;
import com.stageflow.enums.StatutStage;

public interface IStageService {

    List<Stage> findAll();

    Stage findById(Long id);

    Stage create(Stage stage, Long etudiantId,
                 Long entrepriseId);

    Stage update(Long id, Stage stage,
                 Long entrepriseId);

    void delete(Long id);

    Stage affecterEncadrant(Long stageId,
                            Long enseignantId);

    Stage changerStatut(Long id, StatutStage statut);

    List<Stage> findByEtudiant(Long etudiantId);

    List<Stage> findByEnseignant(Long enseignantId);

    Map<String, Long> getStatistiques();
}
