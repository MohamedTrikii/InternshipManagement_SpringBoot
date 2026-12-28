# Gestion des stages et du suivi des étudiants

Mini-projet du cours **Architectures logicielles évoluées : Framework Spring** (M. Mohamed Zayani),
IIT Sfax — Génie Logiciel, A.U. 2026/2027.

L'application permet à un établissement universitaire de gérer les étudiants en stage, les
entreprises d'accueil, les enseignants encadrants et les étapes du suivi des stages.

## Fonctionnalités

| Acteur | Fonctionnalités | Interface |
|---|---|---|
| Administrateur pédagogique | Gérer les étudiants, les enseignants et les entreprises d'accueil ; affecter un enseignant à un étudiant ; consulter les stages et leurs statistiques | SSR (Thymeleaf) + tableau de bord CSR |
| Enseignant encadrant | Consulter ses étudiants et leurs livrables ; gérer les réunions de suivi ; ajouter des observations et recommandations ; valider les étapes du stage | SSR (Thymeleaf) |
| Étudiant stagiaire | Consulter son stage ; déclarer et modifier l'avancement ; déposer ou supprimer ses livrables ; consulter les réunions et les observations de son encadrant | CSR (JavaScript + API REST) |

## Technologies

Java 17 · Spring Boot 3.5 · Spring MVC · Spring Data JPA (Hibernate) · Thymeleaf + Layout Dialect ·
Bootstrap 3.3.7 · MySQL · API REST + JavaScript (`fetch`) · Docker / Docker Compose · JUnit 5.

## Architecture

Architecture multi-couches : **Contrôleurs → Services → Repositories**.

```
spring.stages
├── model        entités JPA
├── repository   interfaces Spring Data JPA
├── service      interfaces IXxxService + implémentations XxxServiceImpl
├── controller   contrôleurs MVC (SSR, vues Thymeleaf)
├── web          contrôleurs REST (API consommée par le CSR)
├── security     jetons JWT de l'API REST
└── dto          objets de transfert pour l'API REST

csr/             client CSR (HTML, CSS, JavaScript), servi par un autre serveur
```

### Trois serveurs séparés

| Serveur | Port | Contenu | Comment il connaît le suivant |
|---|---|---|---|
| Client CSR (nginx ou PHP) | 8081 | `csr/` | `API_URL` dans [csr/config.js](csr/config.js) : adresse et port de l'API |
| Application Spring Boot | 8080 (`server.port`) | pages SSR + API REST | `spring.datasource.url` : adresse et port de la base |
| Base de données MySQL | 3306 | `gestion-stages` | – |

Le client CSR n'utilise que l'API REST : il peut être remplacé par Angular, Flutter ou un autre framework sans modifier
le serveur. Pour un client dans le navigateur, ajouter son adresse à `cors.origines` dans `application.properties`
(ex. `${csr.url},http://localhost:4200`), sinon le navigateur bloque les réponses (CORS).

Les règles de codage sont dans [CONVENTIONS.md](CONVENTIONS.md). Tout le code doit les respecter.

### États d'un stage

| Action | Passage | Qui | Condition |
|---|---|---|---|
| Démarrer | `EN_ATTENTE` → `EN_COURS` | automatique à la date de début, ou encadrant | un étudiant et son encadrant sont affectés |
| Prolonger | reste `EN_COURS` | encadrant | nouvelle date de fin après l'ancienne |
| Terminer | `EN_COURS` → `TERMINE` | automatique après la date de fin, ou encadrant | au moins une étape, toutes validées |
| Annuler | `EN_ATTENTE` ou `EN_COURS` → `ANNULE` | administrateur | – |

`TERMINE` et `ANNULE` sont définitifs : l'étudiant ne peut plus modifier ses étapes ni ses livrables. Ces règles sont dans
`StageServiceImpl`, donc communes aux pages SSR et à l'API REST. Les dates sont vérifiées par `WorkflowAutomatique`
au lancement puis chaque heure (`stages.workflow.*` dans `application.properties`). Si une étape n'est pas validée à la date de
fin, le stage reste `EN_COURS` et l'encadrant voit une alerte : il valide l'étape ou prolonge le stage.

## Équipe et rôles

| Rôle | Membre(s) | Responsabilités |
|---|---|---|
| Étudiant 1 — SSR et interface web | Mohamed ([@MohamedTrikii](https://github.com/MohamedTrikii)) | Pages Thymeleaf, contrôleurs MVC, formulaires, navigation |
| Étudiant 2 — API REST et CSR | Tasnime ([@Tasnimekammoun](https://github.com/Tasnimekammoun)), Amina ([@aminakallel](https://github.com/aminakallel)) | Contrôleurs REST, DTO, interface CSR, appels HTTP, UML, gestion globale des erreurs |
| Étudiant 3 — Métier, persistance et intégration | Ibrahim ([@Ibrahim5501](https://github.com/Ibrahim5501)) | Entités JPA, repositories, services, Docker, tests de persistance |

Le suivi des tâches se fait dans les [issues](../../issues), les [milestones](../../milestones) et le
[tableau Kanban](https://github.com/users/MohamedTrikii/projects/8).

## Workflow Git

- `main` : version stable ; on y merge seulement `develop`, par Pull Request.
- `develop` : branche d'intégration.
- `feature/<rôle>-<sujet>` : une branche par issue, créée depuis `develop`.

Une issue suit le chemin suivant : branche → commits `feat: ... (#12)` → Pull Request vers `develop` → relecture par un
autre membre → merge. Le détail est dans [CONTRIBUTING.md](CONTRIBUTING.md).

## Authentification

L'accès demande une connexion (Spring Security, approche *Stateful* de l'atelier 06, partie 01). Le login, le
mot de passe et le rôle de chaque personne sont dans la table `personne`.

L'API REST utilise les mêmes comptes avec l'approche *Stateless* (partie 02) : `POST /api/auth/login` renvoie un jeton JWT.
Le client CSR a donc sa propre page de connexion.

| Rôle | Login | Mot de passe | Accès |
|---|---|---|---|
| Administrateur | `admin` | `admin` | `/admin/**`, tableau de bord |
| Enseignant | `mohamed.zayani` | `mohamed.zayani` | ses étudiants encadrés |
| Étudiant | `mohamed.triki` | `mohamed.triki` | son propre stage |

> **Base créée avec une ancienne version :** les étudiants et les enseignants sont maintenant enregistrés dans la table
> commune `personne`. Il faut supprimer l'ancienne base `gestion-stages` avant de lancer l'application : elle est recréée
> avec les données de démonstration.

Les autres comptes de démonstration suivent la même règle : le login est le début de l'email et le mot de passe
est identique au login. C'est aussi le cas des étudiants et des enseignants ajoutés par l'API.

Pour un nouvel étudiant ou un nouvel enseignant, l'administrateur saisit le login et le mot de passe dans le formulaire d'ajout. Un étudiant
peut aussi s'inscrire lui-même avec le bouton **S'inscrire** de la page d'authentification.

> Comme dans l'atelier, les mots de passe ne sont pas chiffrés (`NoOpPasswordEncoder`) et la protection CSRF est
> désactivée : cette configuration convient à une démonstration, pas à une mise en production.

## Installation

### Prérequis

- JDK 17, Maven 3.9 (ou le wrapper `mvnw` du projet)
- XAMPP avec MySQL démarré sur le port 3306 (utilisateur `root`, mot de passe vide)
- Eclipse avec Spring Tools 4 (recommandé)

### Lancer en local

```bash
git clone https://github.com/MohamedTrikii/InternshipManagement_SpringBoot.git
cd InternshipManagement_SpringBoot
mvn spring-boot:run
```

Dans un autre terminal, lancer le serveur du client CSR (PHP est fourni avec XAMPP) :

```bash
php -S localhost:8081 -t csr
```

Sous Windows, `start.bat` lance MySQL, l'application et le client CSR ; `stop.bat` les arrête.

La base `gestion-stages` est créée automatiquement (`createDatabaseIfNotExist=true`).
L'application est ensuite accessible sur http://localhost:8080 et le client CSR sur http://localhost:8081.

### Lancer avec Docker

1. Construire le JAR exécutable de l'application :

```bash
mvn package
```

*(ou `./mvnw package` sous Linux/macOS, `.\mvnw.cmd package` sous Windows)*

2. Lancer les conteneurs MySQL 8, application Spring Boot et client CSR (nginx) :

```bash
docker compose up --build
```

Docker démarre d'abord le service `mysql` (`mysql:8`), attend qu'il soit prêt, puis lance l'application avec la variable d'environnement `SPRING_DATASOURCE_URL` pointant vers le conteneur MySQL.
Au premier démarrage, le jeu d'essai de démonstration est inséré automatiquement si la base est vide.

3. Accéder à l'application sur http://localhost:8080 et au client CSR sur http://localhost:8081

4. Arrêter les conteneurs :

```bash
docker compose down
```
