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
@RequestMapping("/api/stages")
public class StageRestController {
    private final RestPortAccess access;
    public StageRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    public List<StageDTO> listerStages(Authentication auth) {
        return access.require().listerStages(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    public StageDTO lireStage(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireStage(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO creerStage(Authentication auth, @Valid @RequestBody StageRequest request) {
        return access.require().creerStage(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StageDTO modifierStage(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody StageRequest request) {
        return access.require().modifierStage(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerStage(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerStage(RestActor.from(auth), id);
    }
}
