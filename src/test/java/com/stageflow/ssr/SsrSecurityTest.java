
package com.stageflow.ssr;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SsrSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void autoriserPageLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void redirigerUtilisateurAnonyme() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void refuserEtudiantEspaceAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void refuserEnseignantEspaceAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void refuserEtudiantEspaceEnseignant() throws Exception {
        mockMvc.perform(get("/enseignant/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void refuserEnseignantEspaceEtudiant() throws Exception {
        mockMvc.perform(get("/etudiant/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void refuserAdminEspaceEnseignant() throws Exception {
        mockMvc.perform(get("/enseignant/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void refuserAdminEspaceEtudiant() throws Exception {
        mockMvc.perform(get("/etudiant/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void refuserSuppressionSansCsrf() throws Exception {
        mockMvc.perform(post("/admin/etudiants/1/supprimer"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void refuserApiTemporaire() throws Exception {
        mockMvc.perform(get("/api/stages"))
                .andExpect(status().isForbidden());
    }
}
