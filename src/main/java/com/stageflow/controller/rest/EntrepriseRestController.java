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
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {
    private final RestPortAccess access;
    public EntrepriseRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EntrepriseDTO> listerEntreprises(Authentication auth) {
        return access.require().listerEntreprises(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EntrepriseDTO lireEntreprise(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireEntreprise(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO creerEntreprise(Authentication auth, @Valid @RequestBody EntrepriseRequest request) {
        return access.require().creerEntreprise(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EntrepriseDTO modifierEntreprise(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody EntrepriseRequest request) {
        return access.require().modifierEntreprise(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEntreprise(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerEntreprise(RestActor.from(auth), id);
    }
}
