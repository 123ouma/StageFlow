package com.stageflow.controller.rest;
import com.stageflow.dto.*;
import com.stageflow.controller.rest.contract.*;
import com.stageflow.exception.rest.BusinessUnavailableException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/demandes-interruption")
public class DemandeInterruptionRestController {
    private final ObjectProvider<InterruptionRestPort> provider;
    public DemandeInterruptionRestController(ObjectProvider<InterruptionRestPort> provider) {
        this.provider = provider;
    }
    private InterruptionRestPort port() {
        var service = provider.getIfAvailable();
        if (service == null) throw new BusinessUnavailableException("Interruption non raccordée");
        return service;
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    public List<DemandeInterruptionDTO> lister(Authentication auth) { return port().lister(RestActor.from(auth)); }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    public DemandeInterruptionDTO lire(Authentication auth, @PathVariable Long id) {
        return port().lire(RestActor.from(auth), id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT')")
    public DemandeInterruptionDTO demander(Authentication auth, @Valid @RequestBody DemandeInterruptionRequest request) {
        return port().demander(RestActor.from(auth), request);
    }
    @PostMapping("/{id}/avis")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public DemandeInterruptionDTO avis(Authentication auth, @PathVariable Long id, @Valid @RequestBody AvisInterruptionRequest request) {
        return port().donnerAvis(RestActor.from(auth), id, request);
    }
    @PostMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public DemandeInterruptionDTO decision(Authentication auth, @PathVariable Long id, @Valid @RequestBody DecisionInterruptionRequest request) {
        return port().decider(RestActor.from(auth), id, request);
    }
}
