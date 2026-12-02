## Issue liée

Closes #

## Description

<!-- Ce que fait cette PR, en quelques lignes. -->

## Comment tester

<!-- URL à ouvrir, données à saisir, résultat attendu. -->

1.
2.

## Captures d'écran (SSR / CSR)

<!-- Facultatif. -->

## Checklist

### Fonctionnement
- [ ] La branche part de `develop` à jour, sans conflit
- [ ] `mvn compile` passe (et `mvn test` s'il y a des tests)
- [ ] L'application démarre et la fonctionnalité a été testée à la main

### Respect de [CONVENTIONS.md](../blob/develop/CONVENTIONS.md)
- [ ] Aucune librairie hors cours ajoutée (pas de Lombok, MapStruct, Spring Security…)
- [ ] Entités : getters/setters manuels, constructeurs, `toString`, `@Column(length = 50)`
- [ ] Contrôleurs : `@RequestMapping(value = ..., method = RequestMethod.X)`, `@Autowired` sur l'attribut, appel des **services** (pas des repositories)
- [ ] Vues : layout commun, Bootstrap 3 local, `th:object` / `th:field` / `th:errors`
- [ ] Nommage en français, commentaires `//` sur les étapes importantes
- [ ] Commits au format `type: description (#issue)`
