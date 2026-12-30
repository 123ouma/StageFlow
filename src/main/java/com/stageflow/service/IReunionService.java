package com.stageflow.service;

import java.util.List;
import com.stageflow.entity.Reunion;

public interface IReunionService {

    List<Reunion> findByStage(Long stageId);

    Reunion findById(Long id);

    Reunion create(Long stageId, Reunion reunion);

    Reunion update(Long id, Reunion reunion);

    void delete(Long id);
}
