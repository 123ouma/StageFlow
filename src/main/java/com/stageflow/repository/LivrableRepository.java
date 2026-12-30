package com.stageflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageId(Long stageId);

    List<Livrable> findByProgressionId(
            Long progressionId);

    List<Livrable> findByStageIdAndProgressionIsNull(
            Long stageId);
}
