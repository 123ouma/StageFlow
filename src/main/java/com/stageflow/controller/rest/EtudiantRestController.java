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
@RequestMapping("/api/etudiants")
public class EtudiantRestController {
    private final RestPortAccess access;
    public EtudiantRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT')")
    public List<EtudiantDTO> listerEtudiants(Authentication auth) {
        return access.require().listerEtudiants(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT')")
    public EtudiantDTO lireEtudiant(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireEtudiant(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO creerEtudiant(Authentication auth, @Valid @RequestBody EtudiantRequest request) {
        return access.require().creerEtudiant(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EtudiantDTO modifierEtudiant(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody EtudiantRequest request) {
        return access.require().modifierEtudiant(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtudiant(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerEtudiant(RestActor.from(auth), id);
    }
}
