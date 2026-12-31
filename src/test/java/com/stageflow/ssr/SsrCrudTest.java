
package com.stageflow.ssr;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SsrCrudTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireGestionEtudiants() throws Exception {
        mvc.perform(get("/admin/etudiants"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireGestionEnseignants() throws Exception {
        mvc.perform(get("/admin/enseignants"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireGestionEntreprises() throws Exception {
        mvc.perform(get("/admin/entreprises"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void interdireGestionStages() throws Exception {
        mvc.perform(get("/admin/stages"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void interdireGestionAffectations() throws Exception {
        mvc.perform(get("/admin/affectations"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireAjoutEtudiant() throws Exception {
        mvc.perform(post("/admin/etudiants/ajouter")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void interdireSuppressionEntreprise() throws Exception {
        mvc.perform(post("/admin/entreprises/1/supprimer")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protegerAjoutEtudiantSansCsrf() throws Exception {
        mvc.perform(post("/admin/etudiants/ajouter"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protegerAjoutEnseignantSansCsrf() throws Exception {
        mvc.perform(post("/admin/enseignants/ajouter"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protegerAjoutEntrepriseSansCsrf() throws Exception {
        mvc.perform(post("/admin/entreprises/ajouter"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protegerAjoutStageSansCsrf() throws Exception {
        mvc.perform(post("/admin/stages/ajouter"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void protegerAffectationSansCsrf() throws Exception {
        mvc.perform(post("/admin/affectations/enregistrer"))
                .andExpect(status().isForbidden());
    }
}
