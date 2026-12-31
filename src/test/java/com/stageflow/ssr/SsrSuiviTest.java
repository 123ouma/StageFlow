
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
class SsrSuiviTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void protegerSuiviEnseignant() throws Exception {
        mvc.perform(get("/enseignant/suivi/stages"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void protegerSuiviEtudiant() throws Exception {
        mvc.perform(get("/etudiant/suivi/stages"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireReunionsEnseignant() throws Exception {
        mvc.perform(get("/enseignant/suivi/reunions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void interdireProgressionsEtudiant() throws Exception {
        mvc.perform(get("/etudiant/suivi/progressions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireCreationReunion() throws Exception {
        mvc.perform(post("/enseignant/suivi/reunions/enregistrer")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireValidationProgression() throws Exception {
        mvc.perform(post("/enseignant/suivi/progressions/1/valider")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void interdireAjoutObservationEnseignant() throws Exception {
        mvc.perform(post("/enseignant/suivi/observations/ajouter")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void interdireDepotLivrableEtudiant() throws Exception {
        mvc.perform(post("/etudiant/suivi/livrables/enregistrer")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void protegerReunionSansCsrf() throws Exception {
        mvc.perform(post("/enseignant/suivi/reunions/enregistrer"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void protegerProgressionSansCsrf() throws Exception {
        mvc.perform(post("/etudiant/suivi/progressions/enregistrer"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void protegerLivrableSansCsrf() throws Exception {
        mvc.perform(post("/etudiant/suivi/livrables/enregistrer"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void protegerObservationSansCsrf() throws Exception {
        mvc.perform(post("/enseignant/suivi/observations/ajouter"))
                .andExpect(status().isForbidden());
    }
}
