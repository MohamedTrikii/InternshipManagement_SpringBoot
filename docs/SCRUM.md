# Organisation Scrum de l'équipe

Ce document définit **comment l'équipe s'organise** : qui fait quoi, dans quel ordre, quand une
tâche est prête ou terminée, et comment on évite les bugs et la confusion. Il complète
[CONTRIBUTING.md](../CONTRIBUTING.md) (le workflow Git) et [CONVENTIONS.md](../CONVENTIONS.md)
(le style de code).

Tableau Kanban : https://github.com/users/MohamedTrikii/projects/8

---

## 1. Rôles

| Rôle Scrum | Qui | Responsabilités |
|---|---|---|
| **Product Owner** | Mohamed | Garde le backlog (issues) clair et priorisé, tranche en cas de doute sur une fonctionnalité, accepte les incréments à la revue de sprint |
| **Scrum Master** | Amina | Anime les rituels, vérifie que le Kanban est à jour, signale les blocages et relance les relectures en retard |
| **Équipe de développement** | Mohamed (SSR), Tasnime + Amina (REST / CSR), Ibrahim (métier / persistance) | Réalise les issues du sprint selon la Definition of Done |

Le « client » est l'énoncé du mini-projet. En cas de doute sur une exigence, on relit l'énoncé avant de demander au Product Owner.

## 2. Sprints

Sprints d'**une semaine**, du jeudi au mercredi. Chaque sprint correspond à un milestone et se termine par un incrément qui **fonctionne** sur `develop`.

| Sprint | Dates | Objectif (incrément livré) | Milestone |
|---|---|---|---|
| **Sprint 1** | 03/12 → 09/12 | Modèle de données complet, repositories, layout SSR, bases REST/CSR, UML de conception | M1 |
| **Sprint 2** | 10/12 → 16/12 | Espace **Administrateur** complet (SSR + REST + tableau de bord CSR) | M2 |
| **Sprint 3** | 17/12 → 23/12 | Espaces **Enseignant** (SSR) et **Étudiant** (CSR), Docker | M3, M4 |
| **Sprint 4** | 24/12 → 30/12 | Tests, documentation, intégration finale v1.0, rapport et vidéo | M5 |

> Les dates sont à ajuster à la date de remise du projet ; seul le champ « Sprint » du Kanban est à modifier.

## 3. Sprint backlog : ordre des tâches

Les tâches d'un même membre se font **dans l'ordre indiqué**. Les tâches de membres différents avancent **en parallèle**.
La colonne « Attend » indique les PR qui doivent être **mergées** avant de pouvoir tester.

### Sprint 1 — Fondations

| Ordre | Issue | Tâche | Responsable | Attend |
|---|---|---|---|---|
| 1 | #4 | Entités Personne, Etudiant, Enseignant | Ibrahim | — |
| 2 | #5 | Entités Entreprise, Stage | Ibrahim | — |
| 3 | #6 | Entités Reunion, Observation, EtapeStage, Livrable | Ibrahim | #5 |
| 4 | **#7** | Repositories — **chemin critique** | Ibrahim | #4, #5, #6 |
| 1 | #8 | Layout, page d'accueil, choix du profil | Mohamed | — |
| 2 | #14–#16 | Préparer les contrôleurs et les vues (PR au sprint 2) | Mohamed | — |
| 1 | #3 | UML : paquetages et classes | Tasnime + Amina | — |
| 2 | #9 | Gestion globale des erreurs | Amina (pilote) | — |
| 2 | #10 | Base CSR (`api.js`) | Tasnime (pilote) | — |

### Sprint 2 — Administrateur

| Ordre | Issue | Tâche | Responsable | Attend |
|---|---|---|---|---|
| 1 | **#11** | Services Etudiant, Enseignant — **débloque le plus de monde** | Ibrahim | #7 |
| 2 | #12 | Service Entreprise | Ibrahim | #7 |
| 3 | #13 | Service Stage et statistiques | Ibrahim | #7 |
| 4 | #33 | Données de démonstration | Ibrahim | #7 |
| 1 | #14, #15 | SSR : étudiants, enseignants | Mohamed | #8, #11 |
| 2 | #16 | SSR : entreprises | Mohamed | #12 |
| 3 | #17 | SSR : affecter un encadrant | Mohamed | #13, #14 |
| 4 | #18, #19 | SSR : stages, statistiques | Mohamed | #13 |
| 1 | #20 | REST : étudiants, enseignants | Tasnime + Amina | #11 |
| 2 | #21 | REST : entreprises, stages, statistiques | Tasnime + Amina | #12, #13 |
| 3 | #22 | CSR : tableau de bord statistique | Tasnime + Amina | #10, #21 |

### Sprint 3 — Enseignant et Étudiant

| Ordre | Issue | Tâche | Responsable | Attend |
|---|---|---|---|---|
| 1 | #23 | Services Reunion, Observation, EtapeStage | Ibrahim | #7 |
| 2 | #29 | Services Livrable, avancement | Ibrahim | #7 |
| 3 | #35 | Docker + docker-compose | Ibrahim | — |
| 1 | #24 | SSR : mes étudiants | Mohamed | #11 |
| 2 | #25, #26, #27 | SSR : réunions, observations, validation des étapes | Mohamed | #23, #24 |
| 1 | #28 | REST : espace enseignant | Tasnime + Amina | #23 |
| 2 | #30 | REST : espace étudiant | Tasnime + Amina | #23, #29 |
| 3 | #31 → #32 | CSR : mon stage, avancement, livrables | Tasnime + Amina | #30 |

### Sprint 4 — Finalisation

| Ordre | Issue | Tâche | Responsable | Attend |
|---|---|---|---|---|
| 1 | #34 | Tests de persistance | Ibrahim | #7 |
| 1 | #36 | Documentation des endpoints REST | Tasnime + Amina | #30 |
| 2 | #37 | UML : déploiement et séquences SSR / CSR | Tasnime + Amina | #35 |
| 1 | #38 | Intégration finale, release v1.0 | Mohamed | toutes |
| 2 | #39 | Rapport + vidéo | Tous | #38 |

## 4. Rituels (courts, adaptés à des étudiants)

| Rituel | Quand | Durée | Contenu | Trace |
|---|---|---|---|---|
| **Sprint planning** | Jeudi, début de sprint | 30 min | Relire les issues du sprint, vérifier qu'elles sont « prêtes » (§5), confirmer qui fait quoi et l'ordre | Champ « Sprint » à jour dans le Kanban |
| **Daily** | Chaque jour, message écrit dans le groupe de l'équipe | 5 min | 1) Ce que j'ai fini · 2) Ce que je fais aujourd'hui · 3) Ce qui me bloque | Messages du groupe |
| **Sprint review** | Mercredi, fin de sprint | 30 min | Démonstration de l'incrément **sur `develop`** ; le PO accepte ou renvoie les issues | Issues fermées ; PR `develop` → `main` si l'incrément est stable |
| **Rétrospective** | Juste après la review | 15 min | Ce qui a bien marché, ce qui a mal marché, **une** action d'amélioration | `docs/sprints/sprint-N.md` (quelques lignes) |

Un blocage annoncé au daily est traité **le jour même** : le Scrum Master contacte la personne qui peut débloquer.

## 5. Definition of Ready (une issue peut être commencée si…)

- [ ] elle a une description et des critères d'acceptation clairs ;
- [ ] elle est assignée, dans un milestone et dans le sprint en cours ;
- [ ] les PR dont elle dépend sont **mergées** (ou bien on ne fait que préparer le code, sans PR) ;
- [ ] le responsable a compris ce qu'il faut faire ; sinon, il pose la question **dans l'issue**.

## 6. Definition of Done (une issue est terminée si…)

- [ ] tous les critères d'acceptation de l'issue sont cochés ;
- [ ] le code respecte [CONVENTIONS.md](../CONVENTIONS.md) (checklist du modèle de PR) ;
- [ ] `mvnw compile` passe, et `mvnw test` s'il y a des tests ;
- [ ] l'application **démarre sur MySQL (XAMPP)** et la fonctionnalité a été testée à la main ;
- [ ] les pages et endpoints existants marchent toujours (test rapide, §8) ;
- [ ] la PR a été **approuvée** par le relecteur prévu (§7) puis mergée dans `develop` ;
- [ ] l'issue est fermée et sa carte est dans **Done**.

## 7. Relectures

| Auteur de la PR | Relecteur | Délai maximum |
|---|---|---|
| Ibrahim | Tasnime ou Amina (elles utilisent ses services) | **le jour même** pour #4–#7 et #11–#13, sinon 24 h |
| Mohamed | Ibrahim | 24 h |
| Tasnime / Amina | Mohamed | 24 h |

Le relecteur **lance l'application** sur sa machine avant d'approuver ; il ne se contente pas de lire le code.

## 8. Éviter les bugs et la confusion

1. **Contrat figé** : après le merge de #7, on ne modifie ni une entité ni une interface `IXxxService` sans l'annoncer dans l'issue concernée et sans l'accord des membres qui l'utilisent.
2. **Petites PR** : une issue = une branche = une PR. Pas de PR qui mélange plusieurs issues.
3. **Branche à jour** : `git pull origin develop` avant de commencer la journée et avant d'ouvrir la PR. Les conflits se résolvent sur sa branche, jamais sur `develop`.
4. **Chacun reste dans son périmètre** (voir `.github/CODEOWNERS`). Pour toucher le code d'un autre rôle, on le prévient d'abord.
5. **`develop` doit toujours démarrer.** Si un merge casse le démarrage : on arrête les merges et l'auteur corrige en priorité (PR `fix/...`).
6. **Test rapide après chaque merge** : démarrer l'application, ouvrir l'accueil, la liste des étudiants et un endpoint `/api/...`.
7. **Bugs** : une issue avec le modèle « Bug » et le label `bug`. Un bug sur `develop` passe **avant** les nouvelles fonctionnalités.
8. **Données de test communes** : on utilise les données de démonstration (#33) plutôt que des saisies personnelles, pour que tout le monde voie la même chose.
9. **Une seule source de vérité** : les décisions se notent dans les issues ou les PR, pas seulement dans le groupe de discussion.

## 9. Kanban

| Colonne | Signification | Qui déplace |
|---|---|---|
| **To do** | Dans le backlog ou le sprint, pas commencée | — |
| **In progress** | Branche créée, développement en cours | le responsable, quand il commence |
| **Review** | PR ouverte, en attente de relecture | le responsable, quand il ouvre la PR |
| **Done** | PR mergée dans `develop`, issue fermée | automatique à la fermeture (sinon le relecteur) |

Règle : **au plus 2 issues « In progress » par personne** en même temps, pour finir avant de commencer autre chose.
