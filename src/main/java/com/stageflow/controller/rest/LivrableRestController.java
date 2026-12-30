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
@RequestMapping("/api/livrables")
public class LivrableRestController {
    private final RestPortAccess access;
    public LivrableRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public List<LivrableDTO> listerLivrables(Authentication auth) {
        return access.require().listerLivrables(RestActor.from(auth));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public LivrableDTO lireLivrable(Authentication auth, @PathVariable("id") Long id) {
        return access.require().lireLivrable(RestActor.from(auth), id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO creerLivrable(Authentication auth, @Valid @RequestBody LivrableRequest request) {
        return access.require().creerLivrable(RestActor.from(auth), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    public LivrableDTO modifierLivrable(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody LivrableRequest request) {
        return access.require().modifierLivrable(RestActor.from(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivrable(Authentication auth, @PathVariable("id") Long id) {
        access.require().supprimerLivrable(RestActor.from(auth), id);
    }
}
