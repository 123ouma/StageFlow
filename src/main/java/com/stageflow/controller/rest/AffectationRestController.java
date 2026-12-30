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
@RequestMapping("/api/affectations")
public class AffectationRestController {
    private final RestPortAccess access;
    public AffectationRestController(RestPortAccess access) { this.access = access; }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEnseignant(Authentication auth, @Valid @RequestBody AffectationRequest request) {
        access.require().affecterEnseignant(RestActor.from(auth), request);
    }
}
