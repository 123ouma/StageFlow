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
@RequestMapping("/api/statistiques")
public class StatistiqueRestController {
    private final RestPortAccess access;
    public StatistiqueRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StatistiqueDTO statistiques(Authentication auth) {
        return access.require().statistiques(RestActor.from(auth));
    }
}
