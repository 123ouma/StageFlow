package com.stageflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Enseignant;

public interface EnseignantRepository
        extends JpaRepository<Enseignant, Long> {
}
