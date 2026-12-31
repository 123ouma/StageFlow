package com.stageflow.controller.rest;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;
import com.stageflow.entity.Administrateur;
import com.stageflow.repository.UtilisateurRepository;

import jakarta.persistence.EntityManager;

/** Scenario complet : JWT, controleurs REST, adaptateur, services et PostgreSQL. */
@SpringBootTest
@Transactional
class ApiScenarioTest {

    private static final String MDP = "Test1234!";

    @Autowired private WebApplicationContext contexte;
    @Autowired private UtilisateurRepository utilisateurs;
    @Autowired private PasswordEncoder encoder;
    @Autowired private EntityManager em;

    private MockMvc mvc;
    private String x;
    private String admin;

    @BeforeEach
    void preparer() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity()).build();
        x = UUID.randomUUID().toString();
        utilisateurs.save(new Administrateur("Admin", "Test",
                "admin-" + x + "@example.com", encoder.encode(MDP)));
        admin = connecter("admin-" + x + "@example.com");
    }

    private String connecter(String email) throws Exception {
        String json = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + email
                        + "\",\"password\":\"" + MDP + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    private ResultActions appeler(MockHttpServletRequestBuilder requete,
            String jeton, String json) throws Exception {
        em.flush();
        em.clear();
        requete.header("Authorization", "Bearer " + jeton);
        if (json != null) {
            requete.contentType(MediaType.APPLICATION_JSON)
                    .content(json.replace('\'', '"'));
        }
        return mvc.perform(requete);
    }

    private int creer(String chemin, String jeton, String json)
            throws Exception {
        return JsonPath.read(appeler(post(chemin), jeton, json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    private int etudiant(String prefixe) throws Exception {
        return creer("/api/etudiants", admin, "{'nom':'Ben Salah',"
                + "'prenom':'Ali','email':'" + prefixe + x
                + "@example.com','matricule':'" + prefixe + x.substring(0, 30)
                + "','filiere':'Info','niveau':'3','motDePasse':'" + MDP + "'}");
    }

    private String stage(int etudiant, int entreprise, String statut) {
        return "{'sujet':'Application web','dateDebut':'2027-02-01',"
                + "'dateFin':'2027-06-30','etudiantId':" + etudiant
                + ",'entrepriseId':" + entreprise
                + (statut == null ? "" : ",'statut':'" + statut + "'") + "}";
    }

    @Test
    void parcoursComplet() throws Exception {

        int etu = etudiant("etu-");
        etudiant("autre-");
        int ens = creer("/api/enseignants", admin, "{'nom':'Trabelsi',"
                + "'prenom':'Mohamed','email':'ens-" + x
                + "@example.com','specialite':'Java','motDePasse':'" + MDP + "'}");
        int ent = creer("/api/entreprises", admin,
                "{'nom':'Tech','adresse':'Sfax'}");

        // Sans stage, l'affectation est refusee
        String affectation = "{'etudiantId':" + etu
                + ",'enseignantId':" + ens + "}";
        appeler(post("/api/affectations"), admin, affectation)
                .andExpect(status().isConflict());

        int id = creer("/api/stages", admin, stage(etu, ent, null));
        appeler(put("/api/stages/" + id), admin, stage(etu, ent, "EN_COURS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
        appeler(put("/api/stages/" + id), admin, stage(etu, ent, "PLANIFIE"))
                .andExpect(status().isConflict());
        appeler(post("/api/affectations"), admin, "{'stageId':" + id
                + ",'enseignantId':" + ens + "}")
                .andExpect(status().isNoContent());
        appeler(post("/api/affectations"), admin, "{'enseignantId':" + ens + "}")
                .andExpect(status().isBadRequest());

        String jEtu = connecter("etu-" + x + "@example.com");
        String jAutre = connecter("autre-" + x + "@example.com");
        String jEns = connecter("ens-" + x + "@example.com");

        appeler(get("/api/stages"), jEtu, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].enseignantNom")
                        .value("Mohamed Trabelsi"));
        appeler(get("/api/etudiants"), jEns, null)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].motDePasse").doesNotExist());

        int prog = creer("/api/progressions", jEtu, "{'stageId':" + id
                + ",'titre':'Backend','pourcentage':60,'description':'Fait'}");
        int liv = creer("/api/livrables", jEtu, "{'stageId':" + id
                + ",'titre':'Rapport','lien':'https://example.com/r'}");
        appeler(put("/api/livrables/" + liv), jEtu, "{'stageId':" + id
                + ",'titre':'Rapport v2','lien':'https://example.com/r'}")
                .andExpect(jsonPath("$.titre").value("Rapport v2"));

        int reu = creer("/api/reunions", jEns, "{'stageId':" + id
                + ",'dateHeure':'2027-03-01T10:00','sujet':'Suivi'}");
        appeler(get("/api/reunions/" + reu), jEtu, null)
                .andExpect(status().isOk());
        appeler(get("/api/reunions/" + reu), jAutre, null)
                .andExpect(status().isForbidden());
        appeler(delete("/api/reunions/" + reu), jEtu, null)
                .andExpect(status().isForbidden());
        appeler(delete("/api/reunions/" + reu), jEns, null)
                .andExpect(status().isNoContent());
        creer("/api/observations", jEns, "{'stageId':" + id
                + ",'contenu':'Bien','recommandation':'Tester'}");
        appeler(post("/api/progressions/" + prog + "/correction"), jEns, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("A_CORRIGER"));
        appeler(put("/api/progressions/" + prog), jEtu, "{'stageId':" + id
                + ",'titre':'Backend corrigé','pourcentage':80,'description':'Corrigé'}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
        appeler(get("/api/etapes-progression/" + prog), jEtu, null)
                .andExpect(status().isOk());
        appeler(post("/api/progressions/" + prog + "/validation"), jEns, null)
                .andExpect(jsonPath("$.validee").value(true));

        appeler(get("/api/observations"), jEtu, null)
                .andExpect(jsonPath("$[0].recommandation").value("Tester"));
        appeler(delete("/api/livrables/" + liv), jEtu, null)
                .andExpect(status().isNoContent());

        // Isolation entre etudiants et separation des roles
        appeler(get("/api/stages"), jAutre, null)
                .andExpect(jsonPath("$.length()").value(0));
        appeler(get("/api/stages/" + id), jAutre, null)
                .andExpect(status().isForbidden());
        appeler(get("/api/progressions/" + prog), jAutre, null)
                .andExpect(status().isForbidden());
        appeler(post("/api/stages"), jEtu, stage(etu, ent, null))
                .andExpect(status().isForbidden());

        appeler(get("/api/dashboard"), jEtu, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreStages").value(1));
        appeler(get("/api/dashboard"), jAutre, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreStages").value(0));
        appeler(get("/api/dashboard"), jEns, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreEtudiants").value(1));
        appeler(get("/api/demandes-interruption"), jEtu, null)
                .andExpect(status().isServiceUnavailable());
        appeler(post("/api/demandes-interruption"), jEns, "{'stageId':" + id + ",'motif':'Test'}")
                .andExpect(status().isForbidden());

        appeler(get("/api/statistiques"), admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreStages").isNumber());
        appeler(get("/api/stages/999999999"), admin, null)
                .andExpect(status().isNotFound());
    }

    @Test
    void motDePasseObligatoireALaCreation() throws Exception {
        appeler(post("/api/enseignants"), admin, "{'nom':'A','prenom':'B',"
                + "'email':'sans-" + x + "@example.com','specialite':'Java'}")
                .andExpect(status().isConflict());
    }
}
