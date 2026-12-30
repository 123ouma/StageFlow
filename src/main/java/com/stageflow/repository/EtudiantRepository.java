package com.stageflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stageflow.entity.Etudiant;

public interface EtudiantRepository
        extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);
}
