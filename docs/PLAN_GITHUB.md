# Plan GitHub — Gestion des stages et du suivi des étudiants

Dépôt : `MohamedTrikii/InternshipManagementSystem_SpringBoot` (privé, déjà créé, contient seulement `README.md`)

## Équipe

| Rôle | Membre(s) | GitHub |
|---|---|---|
| Étudiant 1 — SSR | Mohamed | `MohamedTrikii` |
| Étudiant 2 — REST & CSR (travail en binôme, assignées ensemble) | Tasnime, Amina | `Tasnimekammoun`, `aminakallel` |
| Étudiant 3 — Métier & persistance | Ibrahim | `Ibrahim5501` |

Abréviations utilisées ci-dessous : **MT** = MohamedTrikii, **T+A** = Tasnimekammoun + aminakallel, **IB** = Ibrahim5501.

## Choix appliqués par défaut (questions ouvertes de CONVENTIONS.md)

1. Pas de Spring Security : espaces `/admin`, `/enseignant`, `/etudiant`, et choix du profil dans une liste mémorisée en session.
2. Paquetage racine `spring.stages` (groupe `dev.spring`, artifact `gestion-stages`).
3. Paquetage `service` avec `IXxxService` / `XxxServiceImpl`.
4. Driver `mysql-connector-j` par défaut.
5. Spring Boot 3.5.5.
6. Client CSR en JavaScript natif (`fetch`) dans `static/csr/`.
7. `Personne` en `@MappedSuperclass`.

**Répartition SSR / CSR** : le SSR (Thymeleaf) couvre les espaces **Administrateur** et **Enseignant**.
Le CSR couvre l'espace **Étudiant** et le **tableau de bord statistique** de l'administrateur.
L'API REST couvre les trois acteurs. On a ainsi un vrai cas « intégration CSR/SSR » dans une seule
application, comme le demande l'énoncé, sans faire deux fois les mêmes pages.

## Modèle métier proposé (pour l'UML et les entités)

- `Personne` (`@MappedSuperclass`) : `id`, `nom`, `prenom`, `email`, `telephone`
- `Etudiant` : `matricule`, `niveau`, `encadrant` (`@ManyToOne Enseignant`), `stage` (`@OneToOne(mappedBy)`)
- `Enseignant` : `grade`, `departement`, `etudiants` (`@OneToMany(mappedBy = "encadrant")`)
- `Entreprise` : `nom`, `adresse`, `secteur`, `email`, `telephone`, `stages` (`@OneToMany`)
- `Stage` : `sujet`, `description`, `dateDebut`, `dateFin`, `statut` (`String` : `EN_ATTENTE` / `EN_COURS` / `TERMINE`), `etudiant` (`@OneToOne`, maître), `entreprise` (`@ManyToOne`)
- `Reunion` : `dateReunion`, `sujet`, `compteRendu`, `stage` (`@ManyToOne`)
- `Observation` : `dateObservation`, `contenu`, `recommandation`, `stage` (`@ManyToOne`)
- `EtapeStage` : `libelle`, `description`, `avancement` (0–100, déclaré par l'étudiant), `dateDeclaration`, `validee` (`boolean`), `dateValidation`, `stage` (`@ManyToOne`)
- `Livrable` : `titre`, `lien`, `description`, `dateDepot`, `stage` (`@ManyToOne`)

## Branches

- `main` : stable et protégée (merge uniquement par PR depuis `develop`, une relecture obligatoire).
- `develop` : intégration ; toutes les PR de fonctionnalité y arrivent.
- `feature/<rôle>-<sujet>` : une branche par issue (ou petit groupe d'issues liées), par exemple
  `feature/jpa-entites`, `feature/ssr-admin-etudiants`, `feature/rest-admin`, `feature/csr-etudiant`.

## Labels

`ssr`, `rest`, `csr`, `persistence`, `docker`, `tests`, `docs`, `bug`, `priority:high`.
Les labels par défaut de GitHub restent en place.

## Milestones

- **M1 — Conception & socle** (entités, interfaces de services, structure)
- **M2 — Fonctionnalités Admin**
- **M3 — Fonctionnalités Enseignant**
- **M4 — Fonctionnalités Étudiant**
- **M5 — Docker, tests, intégration finale**

---

## Issues

Les numéros sont ceux attendus à la création (le dépôt n'a encore ni issue ni PR).

### M1 — Conception & socle

**#1 Fichiers de collaboration** — `docs` · MT
Créer README, CONTRIBUTING, CODEOWNERS, le modèle de PR et les modèles d'issues (feature, bug).
- [ ] Les fichiers sont présents sur `develop`.
- [ ] CONTRIBUTING décrit le workflow issue → branche → commits `feat: ... (#n)` → PR vers `develop` → relecture → merge.

**#2 Socle commun** — `priority:high` · MT
Créer `pom.xml`, les paquetages, `application.properties`, `logBack.xml`, Bootstrap 3.3.7 et `mon_style.css`.
Ajouter les signatures des interfaces de services et le squelette des entités (voir la question 1 en fin de document).
- [ ] `mvn compile` passe.
- [ ] L'application démarre sur MySQL (XAMPP) et la base est créée automatiquement.
- [ ] Le code respecte CONVENTIONS.md.

**#3 UML de conception : diagramme de paquetages + diagrammes de classes par couche** — `docs` · T+A
- [ ] Les diagrammes sont dans `docs/uml/` (source + PNG) et suivent le modèle ci-dessus.
- [ ] Chaque diagramme est accompagné d'un commentaire, comme l'exige le rapport.

**#4 Entités `Personne`, `Etudiant`, `Enseignant`** — `persistence` `priority:high` · IB — *bloquée par #2*
- [ ] Le style suit CONVENTIONS §4 : getters/setters manuels, constructeurs, `toString`, `@Column(length=50)`.
- [ ] La validation (`@NotNull`, `@Size`) est en place.
- [ ] Les tables sont générées correctement.

**#5 Entités `Entreprise`, `Stage`** — `persistence` `priority:high` · IB — *bloquée par #2*
- [ ] Relations : `Stage`–`Etudiant` en 1-1, `Stage`–`Entreprise` en N-1.
- [ ] Les cascades sont choisies et justifiées.
- [ ] `@DateTimeFormat` est posé sur les dates.

**#6 Entités de suivi `Reunion`, `Observation`, `EtapeStage`, `Livrable`** — `persistence` · IB — *bloquée par #5*
- [ ] Chaque entité est reliée à `Stage` en N-1, avec `mappedBy` côté `Stage`.

**#7 Repositories et méthodes requêtes** — `persistence` `priority:high` · IB — *bloquée par #4, #5, #6*
- [ ] Un `XxxRepository extends JpaRepository<Xxx, Long>` par entité.
- [ ] Les recherches paginées `findByNomLike(String, Pageable)` existent.
- [ ] Les requêtes utiles sont présentes : `findByEncadrant`, `findByStage`, `countByStatut`, etc.

**#8 Layout SSR, page d'accueil et choix du profil** — `ssr` `priority:high` · MT — *bloquée par #2*
- [ ] `layout.html` (THY-06) contient un menu par espace.
- [ ] La page d'accueil permet de choisir son profil : admin, un enseignant ou un étudiant, mémorisé en session.

**#9 Gestion globale des erreurs** — `rest` `ssr` · T+A — *bloquée par #2*
- [ ] Une classe `@ControllerAdvice` simple est en place.
- [ ] Côté SSR, une page `erreur.html` s'affiche.
- [ ] Côté REST, les erreurs ont un format JSON `{message, statut}` et le code 404 est renvoyé si l'élément est introuvable.

**#10 Base CSR** — `csr` · T+A — *bloquée par #2*
- [ ] `static/csr/` contient `index.html`, `api.js` (fonctions `fetch` communes) et utilise le même Bootstrap.

### M2 — Fonctionnalités Admin

**#11 Implémentation des services `Etudiant` / `Enseignant`** — `persistence` `priority:high` · IB — *bloquée par #7*
- [ ] `EtudiantServiceImpl` et `EnseignantServiceImpl` (`@Service`, `@Autowired` sur le repository) implémentent toutes les signatures de #2.

**#12 Implémentation du service `Entreprise`** — `persistence` · IB — *bloquée par #7*

**#13 Implémentation du service `Stage` : affectation d'un encadrant et statistiques** — `persistence` · IB — *bloquée par #7*
- [ ] `affecterEncadrant(idEtudiant, idEnseignant)` est implémenté.
- [ ] Les statistiques sont disponibles : nombre de stages par statut et par entreprise, étudiants sans encadrant.

**#14 SSR Admin : gestion des étudiants** — `ssr` · MT — *bloquée par #8, #11*
- [ ] Liste paginée avec recherche, ajout, modification, suppression avec confirmation, validation des champs (THY-03..05).

**#15 SSR Admin : gestion des enseignants** — `ssr` · MT — *bloquée par #8, #11*
- [ ] Mêmes critères que #14.

**#16 SSR Admin : gestion des entreprises** — `ssr` · MT — *bloquée par #8, #12*
- [ ] Mêmes critères que #14.

**#17 SSR Admin : affecter un enseignant à un étudiant** — `ssr` · MT — *bloquée par #13, #14*
- [ ] Un formulaire avec un `select` d'enseignants (THY-07) permet l'affectation.
- [ ] L'encadrant apparaît dans la liste des étudiants.

**#18 SSR Admin : gestion et consultation des stages** — `ssr` · MT — *bloquée par #13*
- [ ] Ajout d'un stage avec choix de l'étudiant et de l'entreprise par `select`.
- [ ] Liste filtrable par statut (boutons radio, THY-07 §16).

**#19 SSR Admin : page de statistiques** — `ssr` · MT — *bloquée par #13*
- [ ] Tableaux Thymeleaf des indicateurs de #13.

**#20 REST Admin : DTO et API étudiants / enseignants / affectation** — `rest` · T+A — *bloquée par #11*
- [ ] Endpoints `/api/etudiants`, `/api/enseignants` (CRUD) et `PUT /api/etudiants/{id}/encadrant/{idEns}`.
- [ ] Les DTO sont convertis à la main (`fromEntity`).

**#21 REST Admin : API entreprises, stages, statistiques** — `rest` · T+A — *bloquée par #12, #13*

**#22 CSR Admin : tableau de bord statistique** — `csr` · T+A — *bloquée par #10, #21*
- [ ] La page `static/csr/admin-stats.html` charge `/api/statistiques` par `fetch`.

### M3 — Fonctionnalités Enseignant

**#23 Implémentation des services `Reunion`, `Observation`, `EtapeStage`** — `persistence` · IB — *bloquée par #7*
- [ ] Planifier, modifier et supprimer une réunion.
- [ ] Ajouter une observation.
- [ ] `validerEtape(idEtape)` met à jour `validee` et `dateValidation`.

**#24 SSR Enseignant : mes étudiants affectés** — `ssr` · MT — *bloquée par #8, #11*
- [ ] La liste des étudiants de l'enseignant en session s'affiche, avec un lien vers la fiche de suivi de chacun.

**#25 SSR Enseignant : réunions de suivi** — `ssr` · MT — *bloquée par #23, #24*
- [ ] Ajout, modification, suppression et liste par étudiant.

**#26 SSR Enseignant : observations et recommandations** — `ssr` · MT — *bloquée par #23, #24*

**#27 SSR Enseignant : valider les étapes de progression** — `ssr` · MT — *bloquée par #23, #24*
- [ ] Liste des étapes déclarées par l'étudiant, avec l'avancement et un bouton « Valider ».

**#28 REST Enseignant : API réunions, observations, validation des étapes** — `rest` · T+A — *bloquée par #23*

### M4 — Fonctionnalités Étudiant

**#29 Implémentation des services `Livrable` et déclaration d'avancement** — `persistence` · IB — *bloquée par #7*
- [ ] `declarerAvancement` et `deposerLivrable` sont implémentés.

**#30 REST Étudiant : API de l'espace étudiant** — `rest` · T+A — *bloquée par #29, #23*
- [ ] Endpoints : `GET /api/etudiants/{id}/stage`, `GET/POST .../etapes`, `GET/POST .../livrables`, `GET .../observations`.

**#31 CSR Étudiant : consulter son stage et les observations** — `csr` · T+A — *bloquée par #10, #30*

**#32 CSR Étudiant : déclarer l'avancement et déposer des livrables** — `csr` · T+A — *bloquée par #31*
- [ ] Les formulaires envoient les données par `fetch` en POST.
- [ ] Les erreurs renvoyées par l'API (#9) s'affichent.

### M5 — Docker, tests, intégration finale

**#33 Données de démonstration** — `persistence` · IB — *bloquée par #7*
- [ ] Les données sont insérées dans le `main` (style JPA-06), seulement si `count() == 0`.

**#34 Tests de persistance** — `tests` · IB — *bloquée par #7*
- [ ] Tests `@SpringBootTest` + JUnit 5 sur les repositories et les services.
- [ ] `mvn test` passe.

**#35 Dockerisation** — `docker` `priority:high` · IB — *bloquée par #2*
- [ ] Un `Dockerfile` (temurin 17) et un `docker-compose.yml` (`mysql:8` + application) sont en place.
- [ ] `docker compose up` lance l'application complète.

**#36 Documentation des endpoints REST** — `docs` `rest` · T+A — *bloquée par #30*
- [ ] Le tableau des endpoints (méthode, URL, corps, réponse) est rédigé pour la partie 4 du rapport.

**#37 UML : diagramme de déploiement et séquences SSR / CSR** — `docs` · T+A — *bloquée par #35*

**#38 Intégration finale et release v1.0** — `priority:high` · MT — *bloquée par toutes les issues précédentes*
- [ ] Tests manuels des trois espaces et revue des conventions.
- [ ] PR `develop` → `main`, tag `v1.0`.

**#39 Rapport (15–20 pages) et vidéo** — `docs` · MT + T+A + IB — *bloquée par #38*

---

## Charge par membre

| Membre | Issues |
|---|---|
| MT (SSR) | #1, #2, #8, #14–#19, #24–#27, #38 (+ #39) — 14 issues |
| IB (persistance) | #4–#7, #11–#13, #23, #29, #33–#35 (+ #39) — 12 issues |
| T+A (REST/CSR, en binôme) | #3, #9, #10, #20–#22, #28, #30–#32, #36, #37 (+ #39) — 12 issues |

## GitHub Project

- Projet utilisateur (v2) « Gestion des stages — Kanban », relié au dépôt.
- Colonnes du champ Status : **To do / In progress / Review / Done**.
- Les 39 issues y sont ajoutées, en « To do ».

## Commandes `gh` prévues (dans l'ordre)

1. Inviter `Tasnimekammoun`, `aminakallel` et `Ibrahim5501` comme collaborateurs (droit *write*).
   GitHub ne permet de les assigner aux issues qu'une fois l'invitation **acceptée**.
2. Créer la branche `develop` depuis `main`.
3. Créer les 9 labels et les 5 milestones.
4. Créer les 39 issues avec labels, milestone, assignees et dépendances écrites dans le texte.
   L'assignation des trois collègues est réappliquée après acceptation des invitations.
5. Créer le Project et ajouter les issues.
6. Pousser les fichiers de collaboration (#1) sur `develop`.
7. Protéger `main` et `develop` : PR obligatoire, une relecture obligatoire.

## État

Plan validé et exécuté le 2026-12-01 : branche `develop`, labels, milestones, issues #1 à #39 et [projet Kanban](https://github.com/users/MohamedTrikii/projects/8).
