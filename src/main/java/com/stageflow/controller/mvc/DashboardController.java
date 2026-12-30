
package com.stageflow.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ADMIN"))) {

            return "redirect:/admin/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ENSEIGNANT"))) {

            return "redirect:/enseignant/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ETUDIANT"))) {

            return "redirect:/etudiant/dashboard";
        }

        return "redirect:/login?error";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Authentication authentication, Model model) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Administrateur");

        return "admin/dashboard";
    }

    @GetMapping("/enseignant/dashboard")
    public String enseignantDashboard(
            Authentication authentication, Model model) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Enseignant");

        return "enseignant/dashboard";
    }

    @GetMapping("/etudiant/dashboard")
    public String etudiantDashboard(
            Authentication authentication, Model model) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "Étudiant");

        return "etudiant/dashboard";
    }
}
