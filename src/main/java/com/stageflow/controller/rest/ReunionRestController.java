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
@RequestMapping("/api/reunions")
public class ReunionRestController {
    private final RestPortAccess access;
    public ReunionRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public List<ReunionDTO> listerReunions(Authentication auth) {
        return access.require().listerReunions(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public ReunionDTO lireReunion(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireReunion(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO creerReunion(Authentication auth, @Valid @RequestBody ReunionRequest request) {
        return access.require().creerReunion(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ReunionDTO modifierReunion(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody ReunionRequest request) {
        return access.require().modifierReunion(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerReunion(RestActor.from(auth), id);
    }
}
