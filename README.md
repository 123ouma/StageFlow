# StageFlow

Gestion des stages et du suivi des etudiants : Spring Boot 4, Thymeleaf (SSR),
API REST securisee par JWT, Angular (CSR), PostgreSQL et Docker.

## Lancer avec Docker

1. Copier `env.example` sous le nom `.env` et remplir `DB_PASSWORD`,
   `ADMIN_PASSWORD` et `JWT_SECRET` (32 caracteres minimum).
2. Lancer `docker compose up --build`.

| Interface | Adresse |
|---|---|
| Angular (CSR) | http://localhost:4200 |
| Thymeleaf (SSR) | http://localhost:8080 |
| Swagger (apres connexion SSR) | http://localhost:8080/swagger-ui.html |

Se connecter avec `ADMIN_EMAIL` et `ADMIN_PASSWORD`.

## Ordre de saisie

1. Admin : creer un etudiant, un enseignant et une entreprise.
2. Admin : creer un stage, puis affecter l'encadrant.
3. Etudiant : declarer une progression et deposer un livrable.
4. Enseignant : planifier une reunion, ajouter une observation, valider la progression.

## Tests

Les tests utilisent PostgreSQL : creer la base `stageflow_db`, definir
`DB_PASSWORD`, puis lancer `./mvnw test`. Pour Angular : `npm ci` puis
`npm test` dans `frontend-angular`.
