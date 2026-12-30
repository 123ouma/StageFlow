package com.stageflow.service;

import java.util.List;
import com.stageflow.entity.Progression;

public interface IProgressionService {

    List<Progression> findByStage(Long stageId);

    Progression findById(Long id);

    Progression declarer(Long stageId,
                         Progression progression);

    Progression modifier(Long id,
                         Progression progression);

    Progression valider(Long id);

    Progression demanderCorrection(Long id);
}
