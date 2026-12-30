package com.stageflow.controller.rest;
import com.stageflow.dto.*;
import com.stageflow.controller.rest.contract.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/observations")
public class ObservationRestController {
    private final RestPortAccess access;
    public ObservationRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public List<ObservationDTO> listerObservations(Authentication auth) {
        return access.require().listerObservations(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public ObservationDTO lireObservation(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireObservation(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO creerObservation(Authentication auth, @Valid @RequestBody ObservationRequest request) {
        return access.require().creerObservation(RestActor.from(auth), request);
    }
}
