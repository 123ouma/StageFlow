
package com.stageflow.ssr;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SsrAuthenticationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void afficherLogin() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void refuserIdentifiantsInvalides() throws Exception {
        mvc.perform(post("/login")
                .with(csrf())
                .param("username", "inexistant@example.test")
                .param("password", "Incorrect123!"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void redirigerAdmin() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void redirigerEnseignant() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(redirectedUrl("/enseignant/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void redirigerEtudiant() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(redirectedUrl("/etudiant/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deconnecterUtilisateur() throws Exception {
        mvc.perform(post("/logout").with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }
}
