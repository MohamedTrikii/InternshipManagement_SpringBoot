# API REST – Gestion des stages

Documentation des endpoints REST (tâches #20, #21, #28, #30 – documentation #36).

- **Base** : `http://localhost:8080`
- **Authentification** : jeton JWT dans l'en-tête `Authorization: Bearer <token>` (voir ci-dessous).
- **Format** : JSON (`Content-Type: application/json`), dates au format `yyyy-MM-dd`.
- **Documentation interactive** : Swagger UI sur `/swagger-ui.html`, description OpenAPI sur `/v3/api-docs`.
- **Mapping** : chaque DTO fournit `fromEntity(...)` (entité → DTO) et `toEntity(...)` (DTO → entité), sans bibliothèque externe.

## Codes de retour communs

| Code | Signification |
|---|---|
| 200 | Succès, l'objet ou la liste est renvoyé |
| 201 | Ressource créée, l'objet créé est renvoyé |
| 204 | Suppression réussie, pas de corps |
| 400 | Données invalides (champ obligatoire manquant, contrainte non respectée, identifiant non numérique) |
| 401 | Jeton absent, invalide ou expiré ; login ou mot de passe incorrect |
| 403 | Accès refusé : la ressource appartient à un autre étudiant ou à un étudiant non encadré |
| 404 | Ressource introuvable |
| 409 | Conflit : suppression ou création impossible à cause des données liées, ou changement d'état refusé par le workflow du stage |

> Toutes les erreurs ont le même corps JSON : `{message, statut, erreurs}`. Pour une donnée invalide, `erreurs` associe à chaque champ son message (#9).

---

## Authentification – `/api/auth`

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| POST | `/api/auth/login` | `{username, password}` | `{token, id, role, nom}` | 400, 401 |

L'API ne garde pas de session (*Stateless*) : tout client (JavaScript, Angular, Flutter...) se connecte, garde le `token`,
puis l'envoie avec chaque appel. Il est valable 2 heures, et devient invalide si le serveur redémarre.

```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin"}'
curl http://localhost:8080/api/statistiques -H "Authorization: Bearer <token>"
```

Dans Swagger UI, coller le jeton avec le bouton **Authorize**.

Un client exécuté dans un navigateur sur un autre serveur doit être autorisé (CORS) : ajouter son adresse à
`cors.origines` dans `application.properties`.

## 1. Étudiants – `/api/etudiants` (#20)

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/etudiants?motCle=&page=0&taille=20` | – | `EtudiantDTO[]` | – |
| GET | `/api/etudiants/sans-encadrant` | – | `EtudiantDTO[]` | – |
| GET | `/api/etudiants/{id}` | – | `EtudiantDTO` | 404 |
| POST | `/api/etudiants` | `EtudiantDTO` | 201 + `EtudiantDTO` | 400, 409 (matricule déjà utilisé) |
| PUT | `/api/etudiants/{id}` | `EtudiantDTO` | `EtudiantDTO` | 400, 404, 409 (matricule déjà utilisé) |
| DELETE | `/api/etudiants/{id}` | – | 204 | 404, 409 (l'étudiant a un stage) |
| PUT | `/api/etudiants/{id}/encadrant/{idEns}` | – | `EtudiantDTO` | 400, 404 (étudiant ou enseignant) |

`motCle` (facultatif) filtre sur le nom ; `page` et `taille` valent 0 et 20 par défaut (400 si `page` < 0 ou `taille` < 1).

## 2. Enseignants – `/api/enseignants` (#20, #28)

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/enseignants?motCle=&page=0&taille=20` | – | `EnseignantDTO[]` | – |
| GET | `/api/enseignants/{id}` | – | `EnseignantDTO` | 404 |
| GET | `/api/enseignants/{id}/etudiants` | – | `EtudiantDTO[]` (étudiants encadrés) | 404 |
| POST | `/api/enseignants` | `EnseignantDTO` | 201 + `EnseignantDTO` | 400 |
| PUT | `/api/enseignants/{id}` | `EnseignantDTO` | `EnseignantDTO` | 400, 404 |
| DELETE | `/api/enseignants/{id}` | – | 204 | 404 |

Supprimer un enseignant détache d'abord ses étudiants (ils redeviennent sans encadrant).

## 3. Entreprises – `/api/entreprises` (#21)

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/entreprises?motCle=&page=0&taille=20` | – | `EntrepriseDTO[]` | – |
| GET | `/api/entreprises/{id}` | – | `EntrepriseDTO` | 404 |
| POST | `/api/entreprises` | `EntrepriseDTO` | 201 + `EntrepriseDTO` | 400 |
| PUT | `/api/entreprises/{id}` | `EntrepriseDTO` | `EntrepriseDTO` | 400, 404 |
| DELETE | `/api/entreprises/{id}` | – | 204 | 404, 409 (l'entreprise accueille des stages) |

## 4. Stages – `/api/stages` (#21)

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/stages?motCle=&statut=Tous&page=0&taille=20` | – | `StageDTO[]` | – |
| GET | `/api/stages/{id}` | – | `StageDTO` | 404 |
| GET | `/api/stages/etudiant/{idEtudiant}` | – | `StageDTO` | 404 |
| POST | `/api/stages` | `StageDTO` | 201 + `StageDTO` | 400, 404 (étudiant ou entreprise), 409 (l'étudiant a déjà un stage) |
| PUT | `/api/stages/{id}` | `StageDTO` | `StageDTO` | 400, 404, 409 (l'étudiant a déjà un autre stage) |
| DELETE | `/api/stages/{id}` | – | 204 | 404, 409 (le stage a déjà un suivi) |
| PUT | `/api/stages/{id}/annuler` | – | `StageDTO` (`ANNULE`) | 404, 409 (stage déjà clôturé) |

`statut` : `Tous` (par défaut), `EN_ATTENTE`, `EN_COURS`, `TERMINE` ou `ANNULE`.

Le statut envoyé dans un `POST` ou un `PUT` est ignoré : un nouveau stage est `EN_ATTENTE`, puis son état change
avec `annuler`, `demarrer` et `terminer` (section 6). Il change aussi automatiquement (vérification au lancement, puis chaque heure) :
`EN_COURS` à la date de début si un étudiant et son encadrant sont affectés, `TERMINE` après la date de fin si toutes les
étapes sont validées.

## 5. Statistiques – `/api/statistiques` (#21)

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/statistiques` | – | `StatistiquesDTO` | – |

## 6. Espace enseignant (#28)

L'enseignant connecté est identifié par le paramètre `idEnseignant`. Ce doit être l'id de l'enseignant connecté. Il ne peut agir que sur les stages des étudiants qu'il encadre, sinon la réponse est **403**.

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/enseignants/{idEnseignant}/etudiants/{idEtudiant}/stage` | – | `StageDTO` | 403, 404 |
| GET | `/api/reunions?idStage={idStage}&idEnseignant={id}` | – | `ReunionDTO[]` | 403, 404 |
| POST | `/api/reunions?idEnseignant={id}` | `ReunionDTO` (avec `stageId`) | 201 + `ReunionDTO` | 400, 403, 404 |
| PUT | `/api/reunions/{idReunion}?idEnseignant={id}` | `ReunionDTO` | `ReunionDTO` | 400, 403, 404 |
| DELETE | `/api/reunions/{idReunion}?idEnseignant={id}` | – | 204 | 403, 404 |
| GET | `/api/observations?idStage={idStage}&idEnseignant={id}` | – | `ObservationDTO[]` | 403, 404 |
| POST | `/api/observations?idEnseignant={id}` | `ObservationDTO` (avec `stageId`) | 201 + `ObservationDTO` | 400, 403, 404 |
| DELETE | `/api/observations/{idObservation}?idEnseignant={id}` | – | 204 | 403, 404 |
| GET | `/api/livrables?idStage={idStage}&idEnseignant={id}` | – | `LivrableDTO[]` | 403, 404 |
| GET | `/api/etapes?idStage={idStage}&idEnseignant={id}` | – | `EtapeStageDTO[]` | 403, 404 |
| PUT | `/api/etapes/{idEtape}/validation?idEnseignant={id}` | – | `EtapeStageDTO` (`validee = true`) | 403, 404 |
| PUT | `/api/stages/{idStage}/demarrer?idEnseignant={id}` | – | `StageDTO` (`EN_COURS`) | 403, 404, 409 (stage déjà démarré ou clôturé) |
| PUT | `/api/stages/{idStage}/prolonger?idEnseignant={id}&dateFin=2027-03-31` | – | `StageDTO` (nouvelle `dateFin`) | 400, 403, 404, 409 (stage non démarré ou clôturé, date qui n'est pas après l'ancienne) |
| PUT | `/api/stages/{idStage}/terminer?idEnseignant={id}` | – | `StageDTO` (`TERMINE`) | 403, 404, 409 (stage non démarré, aucune étape ou étape non validée) |

La liste des étudiants encadrés est `GET /api/enseignants/{id}/etudiants` (section 2).

## 7. Espace étudiant – `/api/etudiants/{idEtudiant}/...` (#30)

L'étudiant n'agit que sur son propre stage : une étape ou un livrable d'un autre étudiant renvoie **403**.
Quand le stage est `TERMINE` ou `ANNULE`, il ne peut plus modifier ses étapes ni ses livrables (**409**).
Une étape validée par l'encadrant ne peut plus être modifiée (**409**).

| Méthode | URL | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| GET | `/api/etudiants/{idEtudiant}/stage` | – | `StageDTO` | 404 |
| GET | `/api/etudiants/{idEtudiant}/etapes` | – | `EtapeStageDTO[]` | 404 |
| POST | `/api/etudiants/{idEtudiant}/etapes` | `EtapeStageDTO` | 201 + `EtapeStageDTO` | 400, 404, 409 |
| PUT | `/api/etudiants/{idEtudiant}/etapes/{idEtape}` | `EtapeStageDTO` | `EtapeStageDTO` | 400, 403, 404, 409 |
| GET | `/api/etudiants/{idEtudiant}/livrables` | – | `LivrableDTO[]` | 404 |
| POST | `/api/etudiants/{idEtudiant}/livrables` | `LivrableDTO` | 201 + `LivrableDTO` | 400, 404, 409 |
| DELETE | `/api/etudiants/{idEtudiant}/livrables/{idLivrable}` | – | 204 | 403, 404, 409 |
| GET | `/api/etudiants/{idEtudiant}/reunions` | – | `ReunionDTO[]` | 404 |
| GET | `/api/etudiants/{idEtudiant}/observations` | – | `ObservationDTO[]` | 404 |

---

## DTO

Les champs en **gras** sont obligatoires à la création ; les champs *en italique* sont calculés par le serveur et ignorés en entrée.

| DTO | Champs |
|---|---|
| `EtudiantDTO` | *id*, **nom**, **prenom**, email, telephone, **matricule**, niveau, *encadrantId*, *encadrantNom*, *stageId* |
| `EnseignantDTO` | *id*, **nom**, **prenom**, email, telephone, grade, departement, *nombreEtudiants* |
| `EntrepriseDTO` | *id*, **nom**, adresse, secteur, email, telephone, *nombreStages* |
| `StageDTO` | *id*, **sujet**, description, **dateDebut**, **dateFin**, *statut*, **etudiantId**, *etudiantNom*, **entrepriseId**, *entrepriseNom* |
| `EtapeStageDTO` | *id*, **libelle**, description, avancement (0 à 100), *dateDeclaration*, *validee*, *dateValidation*, *stageId* |
| `LivrableDTO` | *id*, **titre**, **lien**, description, dateDepot (date du jour par défaut), *stageId* |
| `ObservationDTO` | *id*, dateObservation (date du jour par défaut), **contenu**, recommandation, **stageId** (en création) |
| `ReunionDTO` | *id*, **dateReunion**, **sujet**, compteRendu, **stageId** (en création) |
| `StatistiquesDTO` | stagesParStatut (`{statut: nombre}`), stagesParEntreprise (`{entreprise: nombre}`), etudiantsSansEncadrant |

### Exemples

Créer un stage :

```http
POST /api/stages
Content-Type: application/json

{
  "sujet": "Application de gestion des stages",
  "description": "Spring Boot + Thymeleaf",
  "dateDebut": "2026-02-01",
  "dateFin": "2026-05-31",
  "etudiantId": 1,
  "entrepriseId": 3
}
```

Planifier une réunion (enseignant 2, stage 10) :

```http
POST /api/reunions?idEnseignant=2
Content-Type: application/json

{
  "dateReunion": "2026-03-15",
  "sujet": "Point d'avancement",
  "stageId": 10
}
```

Valider une étape :

```http
PUT /api/etapes/3/validation?idEnseignant=2
```
