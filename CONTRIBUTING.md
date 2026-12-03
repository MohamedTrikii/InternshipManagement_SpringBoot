# Contribuer au projet

Ce document décrit comment l'équipe travaille sur le dépôt. Il s'applique à tout le monde, sur
toutes les issues.

## 1. Choisir une issue

- On suit l'ordre des tâches du sprint en cours défini dans [docs/SCRUM.md](docs/SCRUM.md), et on vérifie la *Definition of Ready*.
- On prend une issue **qui nous est assignée**, dans le milestone en cours (M1 d'abord).
- On vérifie la section « Dépendances » : on ne commence pas une issue bloquée par une issue non terminée.
  Exception : le SSR et le REST peuvent avancer en s'appuyant sur les **interfaces de services**, sans
  attendre leur implémentation.
- Sur le [tableau Kanban](https://github.com/users/MohamedTrikii/projects/8), on déplace la carte dans **In progress**.

## 2. Créer une branche

Toujours depuis `develop` à jour :

```bash
git checkout develop
git pull
git checkout -b feature/<rôle>-<sujet>
```

Exemples : `feature/jpa-entites`, `feature/ssr-admin-etudiants`, `feature/rest-admin`,
`feature/csr-etudiant`, `feature/docker`.

Pour une correction de bug : `fix/<sujet>`.

## 3. Commiter

Un commit = une modification cohérente. Le message suit la forme `type: description (#issue)` :

| Type | Usage |
|---|---|
| `feat` | nouvelle fonctionnalité |
| `fix` | correction de bug |
| `docs` | documentation, UML, rapport |
| `test` | tests |
| `refactor` | réorganisation sans changement de comportement |
| `chore` | configuration, pom.xml, Docker |

Exemples :

```
feat: liste paginée des étudiants avec recherche (#14)
fix: perte du mot clé lors du changement de page (#14)
test: tests du repository StageRepository (#34)
```

## 4. Ouvrir une Pull Request

- Base : **`develop`** (jamais `main`).
- Le titre reprend le message principal : `feat: gestion des étudiants (SSR) (#14)`.
- Remplir le modèle de PR et écrire `Closes #14` pour fermer l'issue au merge.
- Avant d'ouvrir la PR :
  - `git pull origin develop` et résoudre les conflits localement ;
  - `mvn compile` (et `mvn test` si des tests existent) passe ;
  - l'application démarre et la fonctionnalité a été testée à la main.
- Déplacer la carte dans **Review**.

## 5. Relecture

- Chaque PR est relue par **au moins un autre membre** que son auteur.
  Les responsables par dossier sont proposés automatiquement (fichier `.github/CODEOWNERS`).
- Le relecteur vérifie le fonctionnement **et** le respect de [CONVENTIONS.md](CONVENTIONS.md) :
  même style que les TP, pas de librairie hors cours, nommage français, commentaires `//`.
- Les remarques se font dans la PR. L'auteur corrige sur la même branche.

## 6. Merge

- Le relecteur merge après approbation (« Squash and merge » ou « Create a merge commit »).
- On supprime la branche après le merge.
- La carte passe dans **Done**.
- `develop` → `main` : seulement aux jalons stables (fin de milestone), par une PR relue.

## 7. Règles importantes

- Ne jamais pousser directement sur `main` ou `develop`.
- Ne pas modifier le code d'un autre rôle sans le prévenir dans l'issue ou la PR.
- Ne jamais commiter de mot de passe ni de fichier généré (`target/`, `.settings/`, `.classpath`, `.project`).
- En cas de doute sur une convention, poser la question dans l'issue avant de coder.
