package com.stageflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Observation;

public interface ObservationRepository
        extends JpaRepository<Observation, Long> {

    List<Observation> findByStageId(Long stageId);

    List<Observation> findByLivrableId(Long livrableId);

    List<Observation> findByProgressionId(
            Long progressionId);

    List<Observation> findByLivrable_Progression_Id(
            Long progressionId);

    List<Observation>
        findByStageIdAndLivrableIsNullAndProgressionIsNull(
            Long stageId);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByLivrableId(Long livrableId);
}
