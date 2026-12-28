package com.stageflow.controller.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import com.stageflow.controller.rest.contract.RestPortAccess;
import com.stageflow.security.stateless.*;
import tools.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthRestController.class, EtudiantRestController.class},
  properties = {"jwt.secret=fake-test-key-only-0123456789abcdef", "jwt.expiration=60000",
      "app.cors.allowed-origins=http://localhost:4200", "springdoc.api-docs.enabled=false"})
@Import({StatelessSecurityConfig.class, JwtService.class, JwtAuthenticationEntryPoint.class,
    JwtAccessDeniedHandler.class, RestPortAccess.class, RestSecurityTest.TestUsers.class})
class RestSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @TestConfiguration
    static class TestUsers {
        @Bean PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }
        @Bean UserDetailsService userDetailsService(PasswordEncoder encoder) {
            return new InMemoryUserDetailsManager(
                User.withUsername("admin-test").password(encoder.encode("test-only")).roles("ADMIN").build(),
                User.withUsername("student-test").password(encoder.encode("test-only")).roles("ETUDIANT").build()
            );
        }
    }

    private String login(String username) throws Exception {
        String json = mvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\""+username+"\",\"password\":\"test-only\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").isString())
            .andExpect(jsonPath("$.password").doesNotExist()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("token").asText();
    }

    @Test void missingJwtIs401() throws Exception {
        mvc.perform(get("/api/etudiants")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
    }
    @Test void malformedJwtIs401() throws Exception {
        mvc.perform(get("/api/etudiants").header("Authorization","Bearer not.a.jwt"))
            .andExpect(status().isUnauthorized());
    }
    @Test void loginValidationIs400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }
    @Test void wrongPasswordIs401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"admin-test\",\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());
    }
    @Test void goodLoginAndMissingAdapterIs503() throws Exception {
        String token=login("admin-test");
        mvc.perform(get("/api/etudiants").header("Authorization","Bearer "+token))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.status").value(503));
    }
    @Test void studentCannotListAllStudents() throws Exception {
        String token=login("student-test");
        mvc.perform(get("/api/etudiants").header("Authorization","Bearer "+token))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }
    @Test void corsAllowed() throws Exception {
        mvc.perform(options("/api/etudiants").header("Origin","http://localhost:4200")
            .header("Access-Control-Request-Method","GET"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:4200"));
    }
}
