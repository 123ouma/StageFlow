package com.stageflow;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.stageflow.exception.*;
import com.stageflow.entity.*;
import com.stageflow.enums.*;
import com.stageflow.repository.*;
import com.stageflow.service.*;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class ComplementsSuiviTest {

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private IProgressionService progressionService;

    @Autowired
    private IObservationService observationService;

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private ReunionRepository reunionRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private ProgressionRepository progressionRepos;

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;
    private Enseignant enseignant;

    private Stage stage;
    private Stage autreStage;

    private Progression progression;
    private Progression autreProgression;

    // Preparation des donnees avant chaque test

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String password =
                passwordEncoder.encode("Test1234!");

        etudiant = etudiantRepos.save(
            new Etudiant(
                "Ali",
                "Ahmed",
                "etu-" + suffixe + "@example.com",
                password,
                "E-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        autreEtudiant = etudiantRepos.save(
            new Etudiant(
                "Sami",
                "Mohamed",
                "autre-" + suffixe + "@example.com",
                password,
                "A-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        enseignant = enseignantRepos.save(
            new Enseignant(
                "Ben Ali",
                "Salah",
                "ens-" + suffixe + "@example.com",
                password,
                "Informatique"
            )
        );

        Entreprise entreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact@example.com",
                "74123456"
            )
        );

        stage = new Stage(
                "Application Spring Boot",
                "Stage de developpement",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                etudiant,
                entreprise
        );

        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);

        stage = stageRepos.save(stage);

        autreStage = stageRepos.save(
            new Stage(
                "Application Angular",
                "Autre stage",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                autreEtudiant,
                entreprise
            )
        );

        progression = progressionRepos.save(
            new Progression(
                "Conception UML",
                "Diagrammes termines.",
                stage
            )
        );

        autreProgression = progressionRepos.save(
            new Progression(
                "Developpement Angular",
                "Interface terminee.",
                autreStage
            )
        );

        entityManager.flush();

        connecter(etudiant.getEmail(), "ETUDIANT");
    }

    // Simulation de l'authentification

    private void connecter(String email, String role) {

        var auth =
            new UsernamePasswordAuthenticationToken(
                email,
                null,
                AuthorityUtils.createAuthorityList(
                        "ROLE_" + role)
            );

        SecurityContextHolder.getContext()
                .setAuthentication(auth);
    }

    // Preparation d'un livrable valide

    private Livrable creerDonneesLivrable() {

        Livrable livrable = new Livrable();

        livrable.setTitre("Diagramme UML");

        livrable.setDescription(
                "Diagramme de classes du projet");

        livrable.setLien(
                "https://example.com/uml");

        return livrable;
    }

    // Nettoyage du contexte de securite

    @AfterEach
    void deconnecter() {

        SecurityContextHolder.clearContext();
    }

    private void enEtudiant() {
        connecter(etudiant.getEmail(), "ETUDIANT");
    }

    private void enAutreEtudiant() {
        connecter(autreEtudiant.getEmail(), "ETUDIANT");
    }

    private void enEnseignant() {
        connecter(enseignant.getEmail(), "ENSEIGNANT");
    }

    // Force la relecture depuis la base

    private void relire() {
        entityManager.flush();
        entityManager.clear();
    }

    // Pourcentage d'avancement

    private Progression donneesProgression(Integer pourcentage) {

        Progression p = new Progression();
        p.setTitre("Backend");
        p.setDescription("Services termines");
        p.setPourcentage(pourcentage);
        return p;
    }

    @Test
    void pourcentageEstEnregistreEtConserve() {

        Long id = progressionService.declarer(
                stage.getId(), donneesProgression(60)).getId();
        relire();
        assertEquals(60, progressionService
                .findById(id).getPourcentage());

        progressionService.modifier(
                id, donneesProgression(null));
        relire();
        assertEquals(60, progressionService
                .findById(id).getPourcentage());

        progressionService.modifier(
                id, donneesProgression(100));
        relire();
        assertEquals(100, progressionService
                .findById(id).getPourcentage());
    }

    @Test
    void pourcentageHorsLimitesEstRefuse() {

        for (int valeur : new int[] {-1, 101}) {
            assertThrows(BusinessException.class, () ->
                progressionService.declarer(stage.getId(),
                        donneesProgression(valeur)));
        }
    }

    // Recommandation

    @Test
    void recommandationEstEnregistree() {

        enEnseignant();
        Long id = observationService.ajouterGenerale(
                stage.getId(), "Bon travail",
                " Ajouter des tests ").getId();
        relire();

        enEtudiant();
        assertEquals("Ajouter des tests", observationService
                .findById(id).getRecommandation());
    }

    @Test
    void recommandationTropLongueEstRefusee() {

        enEnseignant();
        assertThrows(BusinessException.class, () ->
            observationService.ajouterGenerale(stage.getId(),
                    "Contenu", "x".repeat(3001)));
    }

    // Modification et suppression d'un livrable

    private Long deposer(Long progressionId) {
        return livrableService.deposer(stage.getId(),
                progressionId, creerDonneesLivrable()).getId();
    }

    @Test
    void modifierLivrable() {

        Long id = deposer(null);
        Livrable donnees = creerDonneesLivrable();
        donnees.setTitre("Diagramme UML v2");
        livrableService.modifier(id, donnees);
        relire();
        assertEquals("Diagramme UML v2",
                livrableService.findById(id).getTitre());
    }

    @Test
    void supprimerLivrable() {

        Long id = deposer(null);
        livrableService.supprimer(id);
        relire();
        assertThrows(ResourceNotFoundException.class,
                () -> livrableService.findById(id));
    }

    @Test
    void livrableCommenteNonSupprimable() {

        Long id = deposer(null);
        enEnseignant();
        observationService.ajouterSurLivrable(id, "A revoir");
        enEtudiant();
        assertThrows(BusinessException.class,
                () -> livrableService.supprimer(id));
    }

    @Test
    void livrableValideEstFige() {

        Long id = deposer(progression.getId());
        enEnseignant();
        progressionService.valider(progression.getId());
        enEtudiant();
        assertThrows(BusinessException.class, () ->
            livrableService.modifier(id, creerDonneesLivrable()));
        assertThrows(BusinessException.class,
                () -> livrableService.supprimer(id));
    }

    // Un autre etudiant n'a aucun acces

    @Test
    void autreEtudiantEstRefuse() {

        Long livrable = deposer(null);
        enEnseignant();
        Long observation = observationService.ajouterGenerale(
                stage.getId(), "Contenu").getId();
        Long reunion = reunionRepos.save(new Reunion(
                LocalDateTime.of(2027, 3, 1, 10, 0),
                "Suivi", stage)).getId();
        assertEquals("Suivi",
                reunionService.findById(reunion).getObjet());

        enAutreEtudiant();
        assertRefuse(() -> livrableService.findById(livrable));
        assertRefuse(() -> livrableService.modifier(
                livrable, creerDonneesLivrable()));
        assertRefuse(() -> livrableService.supprimer(livrable));
        assertRefuse(() ->
                observationService.findById(observation));
        assertRefuse(() -> reunionService.findById(reunion));
        assertRefuse(() ->
                progressionService.findById(progression.getId()));
    }

    private void assertRefuse(
            org.junit.jupiter.api.function.Executable action) {
        assertThrows(ForbiddenOperationException.class, action);
    }
}
