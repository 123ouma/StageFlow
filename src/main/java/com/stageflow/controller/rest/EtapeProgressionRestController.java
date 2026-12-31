package com.stageflow.controller.rest;
import com.stageflow.dto.*;
import com.stageflow.controller.rest.contract.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Variante nommée selon l'énoncé ; mêmes services et mêmes autorisations que /api/progressions. */
@RestController
@RequestMapping("/api/etapes-progression")
public class EtapeProgressionRestController {
    private final RestPortAccess access;
    public EtapeProgressionRestController(RestPortAccess access) { this.access = access; }
    @GetMapping
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public List<EtapeProgressionDTO> lister(Authentication auth) {
        return access.require().listerProgressions(RestActor.from(auth)).stream().map(EtapeProgressionDTO::from).toList();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENSEIGNANT','ETUDIANT')")
    public EtapeProgressionDTO lire(Authentication auth, @PathVariable("id") Long id) {
        return EtapeProgressionDTO.from(access.require().lireProgression(RestActor.from(auth), id));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT')")
    public EtapeProgressionDTO declarer(Authentication auth, @Valid @RequestBody ProgressionRequest request) {
        return EtapeProgressionDTO.from(access.require().creerProgression(RestActor.from(auth), request));
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    public EtapeProgressionDTO modifier(Authentication auth, @PathVariable("id") Long id,
                                       @Valid @RequestBody ProgressionRequest request) {
        return EtapeProgressionDTO.from(access.require().modifierProgression(RestActor.from(auth), id, request));
    }
    @PostMapping("/{id}/validation")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public EtapeProgressionDTO valider(Authentication auth, @PathVariable("id") Long id,
                                      @Valid @RequestBody ValidationProgressionRequest request) {
        var actor = RestActor.from(auth);
        var p = request.validee() ? access.require().validerProgression(actor, id)
                                  : access.require().demanderCorrection(actor, id);
        return EtapeProgressionDTO.from(p);
    }
}
