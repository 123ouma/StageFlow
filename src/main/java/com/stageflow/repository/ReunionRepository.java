package com.stageflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Reunion;

public interface ReunionRepository
        extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageId(Long stageId);
}
