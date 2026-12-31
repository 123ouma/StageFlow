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
@RequestMapping("/api/progressions")
public class ProgressionRestController {
    private final RestPortAccess access;
    public ProgressionRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public List<ProgressionDTO> listerProgressions(Authentication auth) {
        return access.require().listerProgressions(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public ProgressionDTO lireProgression(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireProgression(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgressionDTO creerProgression(Authentication auth, @Valid @RequestBody ProgressionRequest request) {
        return access.require().creerProgression(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ProgressionDTO modifierProgression(Authentication auth, @PathVariable("id") Long id,
                                             @Valid @RequestBody ProgressionRequest request) {
        return access.require().modifierProgression(RestActor.from(auth), id, request);
    }

    @PostMapping("/{id}/correction")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ProgressionDTO demanderCorrection(Authentication auth, @PathVariable("id") Long id) {
        return access.require().demanderCorrection(RestActor.from(auth), id);
    }

    @PostMapping("/{id}/validation")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ProgressionDTO validerProgression(Authentication auth, @PathVariable("id") Long id,
                                             @Valid @RequestBody(required=false) ValidationProgressionRequest request) {
        var actor = RestActor.from(auth);
        if (request != null && !request.validee()) return access.require().demanderCorrection(actor, id);
        return access.require().validerProgression(actor, id);
    }
}
