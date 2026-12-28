package com.stageflow.controller.rest.contract;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import com.stageflow.exception.rest.BusinessUnavailableException;
@Component
public class RestPortAccess {
    private final ObjectProvider<StageFlowRestPort> provider;
    public RestPortAccess(ObjectProvider<StageFlowRestPort> provider) { this.provider = provider; }
    public StageFlowRestPort require() {
        StageFlowRestPort p = provider.getIfAvailable();
        if (p == null) throw new BusinessUnavailableException("Service métier non raccordé");
        return p;
    }
}
