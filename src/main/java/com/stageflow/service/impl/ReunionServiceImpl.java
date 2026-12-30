package com.stageflow.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stageflow.exception.*;
import com.stageflow.entity.*;
import com.stageflow.repository.ReunionRepository;
import com.stageflow.security.ControleAcces;
import com.stageflow.service.*;

@Service
@Transactional
public class ReunionServiceImpl
        implements IReunionService {

    private final ReunionRepository reunionRepos;
    private final IStageService stageService;
    private final ControleAcces acces;

    public ReunionServiceImpl(
            ReunionRepository reunionRepos,
            IStageService stageService,
            ControleAcces acces) {

        this.reunionRepos = reunionRepos;
        this.stageService = stageService;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> findByStage(Long stageId) {

        stageService.findById(stageId);

        return reunionRepos.findByStageId(stageId);
    }

    @Override
    public Reunion create(Long stageId, Reunion donnees) {

        Stage stage = stageService.findById(stageId);

        acces.verifierEnseignant(stage);

        verifierDonnees(donnees);

        Reunion reunion = new Reunion(
                donnees.getDateHeure(),
                donnees.getObjet(),
                stage
        );

        reunion.setCompteRendu(donnees.getCompteRendu());

        return reunionRepos.save(reunion);
    }

    @Override
    public Reunion update(Long id, Reunion donnees) {

        Reunion reunion = trouver(id);

        acces.verifierEnseignant(reunion.getStage());

        verifierDonnees(donnees);

        reunion.setDateHeure(donnees.getDateHeure());
        reunion.setObjet(donnees.getObjet());
        reunion.setCompteRendu(donnees.getCompteRendu());

        return reunionRepos.save(reunion);
    }

    @Override
    public void delete(Long id) {

        Reunion reunion = trouver(id);

        acces.verifierEnseignant(reunion.getStage());

        reunionRepos.delete(reunion);
    }

    @Override
    @Transactional(readOnly = true)
    public Reunion findById(Long id) {

        Reunion reunion = trouver(id);

        acces.verifierConsultationStage(
                reunion.getStage());

        return reunion;
    }

    private Reunion trouver(Long id) {

        return reunionRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Reunion introuvable : " + id));
    }

    private void verifierDonnees(Reunion reunion) {

        ValidationMetier.obligatoire(
                reunion.getObjet(), "Objet");

        if (reunion.getDateHeure() == null) {

            throw new BusinessException(
                    "La date de reunion est obligatoire.");
        }
    }
}
