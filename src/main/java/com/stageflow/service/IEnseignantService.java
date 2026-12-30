package com.stageflow.service;

import java.util.List;

import com.stageflow.entity.Enseignant;

public interface IEnseignantService {

    List<Enseignant> findAll();

    Enseignant findById(Long id);

    Enseignant create(Enseignant enseignant);

    Enseignant update(Long id, Enseignant enseignant);

    void delete(Long id);
}
