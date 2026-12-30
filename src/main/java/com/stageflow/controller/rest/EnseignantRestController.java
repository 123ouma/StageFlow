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
@RequestMapping("/api/enseignants")
public class EnseignantRestController {
    private final RestPortAccess access;
    public EnseignantRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EnseignantDTO> listerEnseignants(Authentication auth) {
        return access.require().listerEnseignants(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EnseignantDTO lireEnseignant(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireEnseignant(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO creerEnseignant(Authentication auth, @Valid @RequestBody EnseignantRequest request) {
        return access.require().creerEnseignant(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EnseignantDTO modifierEnseignant(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody EnseignantRequest request) {
        return access.require().modifierEnseignant(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEnseignant(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerEnseignant(RestActor.from(auth), id);
    }
}
