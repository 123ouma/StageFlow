package com.stageflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Entreprise;

public interface EntrepriseRepository
        extends JpaRepository<Entreprise, Long> {
}
