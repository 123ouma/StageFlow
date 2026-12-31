package com.stageflow.controller.rest;

import com.stageflow.dto.*;
import com.stageflow.controller.rest.contract.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardRestController {
    private final RestPortAccess access;
    public DashboardRestController(RestPortAccess access) { this.access = access; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    public DashboardDTO dashboard(Authentication auth) {
        var actor = RestActor.from(auth);
        var port = access.require();
        if (actor.roles().contains("ROLE_ADMIN")) {
            var s = port.statistiques(actor);
            return new DashboardDTO(s.nombreEtudiants(), s.nombreEnseignants(), s.nombreEntreprises(),
                s.nombreStages(), s.stagesEnCours(), s.stagesTermines(), null, null, null, null);
        }
        var stages = port.listerStages(actor);
        Long etudiants = actor.roles().contains("ROLE_ENSEIGNANT")
            ? (long) port.listerEtudiants(actor).size() : null;
        return new DashboardDTO(etudiants, null, null, stages.size(),
            stages.stream().filter(x -> "EN_COURS".equals(x.statut())).count(),
            stages.stream().filter(x -> "TERMINE".equals(x.statut())).count(),
            (long) port.listerReunions(actor).size(), (long) port.listerObservations(actor).size(),
            (long) port.listerProgressions(actor).size(), (long) port.listerLivrables(actor).size());
    }
}
