package com.stageflow.service;

import java.util.List;

import com.stageflow.entity.Entreprise;

public interface IEntrepriseService {

    List<Entreprise> findAll();

    Entreprise findById(Long id);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    void delete(Long id);
}
