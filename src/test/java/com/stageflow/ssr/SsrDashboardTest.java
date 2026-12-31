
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
class SsrDashboardTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void protegerDashboardGeneral() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void protegerDashboardEnseignant() throws Exception {
        mvc.perform(get("/enseignant/dashboard"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void protegerDashboardEtudiant() throws Exception {
        mvc.perform(get("/etudiant/dashboard"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void verifierRouteDashboardAdmin() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void verifierRouteDashboardEnseignant() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void verifierRouteDashboardEtudiant() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/dashboard"));
    }
}
