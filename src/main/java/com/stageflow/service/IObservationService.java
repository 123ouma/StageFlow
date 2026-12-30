package com.stageflow.service;

import java.util.List;

import com.stageflow.entity.Observation;

public interface IObservationService {

    // Toutes les observations du stage
    List<Observation> findByStage(Long stageId);

    // Consulter une observation
    Observation findById(Long id);

    // Observations generales uniquement
    List<Observation> findGeneralesByStage(Long stageId);

    // Observations directes d'un livrable
    List<Observation> findByLivrable(Long livrableId);

    // Observations directes d'une progression
    List<Observation> findDirectesByProgression(
            Long progressionId);

    // Observations directes et indirectes
    // d'une progression
    List<Observation> findToutesByProgression(
            Long progressionId);

    // Observations directes et indirectes
    // d'un livrable
    List<Observation> findToutesByLivrable(
            Long livrableId);

    // Ajouter une observation generale
    Observation ajouterGenerale(
            Long stageId, String contenu);

    // Ajouter une observation generale
    // avec une recommandation facultative
    Observation ajouterGenerale(
            Long stageId, String contenu,
            String recommandation);

    // Ajouter une observation sur un livrable
    Observation ajouterSurLivrable(
            Long livrableId, String contenu);

    // Ajouter une observation sur une progression
    Observation ajouterSurProgression(
            Long progressionId, String contenu);
}
