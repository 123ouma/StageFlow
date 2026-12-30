package com.stageflow.service;
import java.util.List;

import com.stageflow.entity.Etudiant;
public interface IEtudiantService {

    List<Etudiant> findAll();

    Etudiant findById(Long id);

    Etudiant create(Etudiant etudiant);

    Etudiant update(Long id, Etudiant etudiant);

    void delete(Long id);
}
