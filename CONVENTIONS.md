# CONVENTIONS.md — Gestion des stages et du suivi des étudiants

Ce document fixe **comment on écrit le code** dans ce projet. Il reprend ce qui a été fait
en cours et en TP (M. Zayani, A.U. 2026/2027). Chaque règle cite le support d'où elle vient.
Objectif : le code doit avoir l'air écrit par **une seule personne qui a suivi ce cours**.

> Légende des sources
> - **JPA-xx** = `Atelier_Framework_spring_01--JPA--Partie-xx.pdf`
> - **THY-xx** = `Atelier_Framework_spring_04--Thymeleaf_Partie_xx.pdf`
> - **MVN-xx** = `Atelier_Framework_spring_01--Maven--Partie-xx.pdf`
> - **IOC-TP** = `Atelier_Framework_spring_02--IoC.pdf` (+ `pieces_jointes.zip/config.xml`)
> - **C-IOC** = `Framework-Spring-03---Spring IoC.pdf`
> - **C-ARCHI** = `Framework-Spring-04---Architectures logicielles.pdf`
> - **C-PERS** = `Framework-Spring-05---Persistance avec Spring.pdf`
> - **ÉNONCÉ** = `Mini-projet-Spring-Boot.pdf`
>
> Les points marqués **⚠️ HORS COURS** ne sont dans aucun support : l'énoncé les exige, donc on
> les fait, mais au niveau le plus simple possible.
> Les points marqués **❓ À VALIDER** attendent une décision de l'équipe.

---

## 1. Versions et outils

| Élément | Valeur retenue | Source |
|---|---|---|
| Java | **17** | THY-01 (Spring Initializr : « Java : 17 »), IOC-TP §48 (`<java.version>17</java.version>`) |
| Spring Boot | **3.5.5** (parent `spring-boot-starter-parent`) ❓ | IOC-TP §48 utilise 3.5.5 ; THY-01 utilise 3.1.5. On prend la plus récente vue en classe. |
| Build | Maven, packaging `jar` | THY-01, MVN-01..05 |
| IDE | Eclipse + Spring Tools 4 | JPA-01 |
| Base de données | MySQL via **XAMPP** (port 3306, user `root`, mot de passe vide) | JPA-02 |
| Création du projet | Spring Initializr (start.spring.io) ou « Spring Starter Project » | THY-01, JPA-01 |
| Persistance | Imports **`jakarta.persistence.*`** (et non `javax`) | JPA-02, JPA-06 |

## 2. `pom.xml` : dépendances vues en classe

Dépendances utilisées dans les TP (THY-01, THY-02, THY-04, THY-06) :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
<dependency>
    <groupId>nz.net.ultraq.thymeleaf</groupId>
    <artifactId>thymeleaf-layout-dialect</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

- **Driver MySQL** : les TP remplacent le driver par `mysql-connector-java 5.1.6`, *« sinon garder la
  version du driver donnée par défaut »* (JPA-01 §15). On **garde le driver par défaut**
  `mysql-connector-j`, celui que le cours magistral montre (C-PERS, « Dépendances Maven »).
  La version 5.1.6 date de 2008. Elle pose problème avec Hibernate 6 et avec l'image Docker MySQL 8. ❓
- **Interdit** (absent du cours) : Lombok, MapStruct, ModelMapper, Swagger/OpenAPI,
  WebJars, H2 en production.

## 3. Structure et noms des paquetages

Modèle des TP (JPA-02..08, THY-01) : un paquetage racine, puis un sous-paquetage par couche.

```
src/main/java/<racine>/
├── StagesApplication.java        // classe @SpringBootApplication
├── model/                        // entités JPA                (JPA-02 : spring.jpa.model)
├── repository/                   // interfaces Spring Data     (JPA-04 : spring.jpa.repository)
├── service/                      // interfaces + implémentations métier  (voir §6)
├── controller/                   // contrôleurs MVC (SSR)      (THY-01 : spring.jpa.controller)
├── web/  ⚠️                      // contrôleurs REST           (hors cours, voir §8)
└── dto/  ⚠️                      // DTO pour le REST           (hors cours, voir §8)
src/main/resources/
├── application.properties
├── logBack.xml                   // (JPA-03 §6, THY-01 §15)
├── static/css/bootstrap.min.css  // Bootstrap 3.3.7 fourni     (THY-02 §3)
├── static/css/mon_style.css      // (THY-02 §13, THY-04 §24)
└── templates/                    // vues Thymeleaf             (THY-01)
csr/                              // client CSR, sur son propre serveur (hors cours, voir §8)
```

- Noms de paquetages **au singulier** : `model`, `repository`, `controller` (JPA-02, JPA-04, THY-01).
  On ne dit ni `entities` ni `dao` (le DAO avec EntityManager, c'est « l'approche 1 », JPA-03 ;
  le projet utilise l'approche 2, Spring Data).
- **❓ Paquetage racine** : les TP utilisent `spring.jpa` (groupe `spring.jpa` ou `dev.spring`).
  Proposition : groupe `dev.spring`, artifact `gestion-stages`, paquetage racine `spring.stages`.
- La classe principale est **à la racine** du paquetage, pour que le scan des composants trouve
  tous les sous-paquetages (IOC-TP §51 : erreur `NoSuchBeanDefinitionException` sinon).

## 4. Entités JPA (`model`)

Modèle : `Produit`, `Categorie`, `Stock`, `Responsable` (JPA-02, JPA-06..09, THY-01).

| Règle | Exemple | Source |
|---|---|---|
| `@Entity` sur la classe ; `implements Serializable` facultatif (vu dans JPA-02, pas dans les suivants) | `@Entity public class Etudiant` | JPA-02, JPA-06 |
| Identifiant `Long id` avec `@Id @GeneratedValue` (**sans** `strategy`) | `@Id @GeneratedValue private Long id;` | JPA-02, JPA-06, THY-01 |
| Chaînes limitées avec `@Column(length = 50)` | `@Column(length = 50) private String nom;` | JPA-02 §2, JPA-06 |
| Dates : `java.util.Date` + `@Temporal(TemporalType.DATE)` + `@DateTimeFormat(pattern = "yyyy-MM-dd")` | `dateDebut`, `dateFin` | JPA-06, THY-04 §15 |
| Booléens : `boolean` + `isXxx()` / `setXxx()` | `private boolean valide;` | THY-07 §9 |
| **Getters/setters écrits à la main** (générés par Eclipse), **pas de Lombok** | — | toutes les entités des TP |
| Constructeurs : vide `public X() { super(); }` + constructeur(s) avec champs sans `id` | `public Etudiant(String nom, String prenom)` | JPA-02, JPA-06 |
| `toString()` redéfini avec `@Override` | `"Etudiant [id=" + id + ", nom=" + nom + "]"` | JPA-06, JPA-07 |
| Collections typées `Collection<X>` initialisées par `new ArrayList<X>()` | `private Collection<Stage> stages = new ArrayList<Stage>();` | JPA-06, JPA-07 |

**Relations** (C-PERS « Gestion des relations », JPA-06..08) :

```java
// côté maître (porte la clé étrangère)
@ManyToOne
private Enseignant encadrant;

// côté esclave
@OneToMany (mappedBy = "encadrant")
private Collection <Etudiant> etudiants = new ArrayList<Etudiant>();
```

- `mappedBy` toujours sur le côté « 1 » / esclave (JPA-06 §3).
- `@ManyToMany` : collection côté maître, `mappedBy` côté esclave (JPA-07).
- `@OneToOne` : `cascade = {CascadeType.PERSIST}` côté maître, `mappedBy` côté esclave (JPA-08).
- **Cascade** : écrite sous forme de tableau quand on veut plusieurs types,
  `cascade = {CascadeType.REMOVE, CascadeType.MERGE, CascadeType.PERSIST}` (THY-01 `Categorie`),
  ou `CascadeType.ALL` (JPA-06 §19). Jamais sur `@ManyToOne` (C-PERS).
- **Fetch** : on laisse la valeur par défaut (LAZY). Le problème « no Session » se règle par
  `enable_lazy_load_no_trans=true` dans `application.properties` (JPA-06 §9), pas par `EAGER`.
- **Héritage** (`Personne` → `Etudiant`, `Enseignant`, `Administrateur`) : stratégies vues en JPA-09..12.
  Choix : `Personne` est une `@Entity` avec `InheritanceType.JOINED` et des champs communs `protected`.
  L'administrateur est une `Personne` ayant le rôle ADMIN.
  ❓ Si on a besoin d'un repository polymorphe (un login commun), on prend
  `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` + `@DiscriminatorColumn(name = "TYPE_PERSONNE")` (JPA-10).

**Validation** (THY-04 §19-20), placée directement dans l'entité :

```java
@NotNull                // interdire une valeur null
@Size(min=3, max=50)    // spécifier la taille acceptée
private String nom;
```

> Remarque : le TP écrit `javax.validation.constraints`. Avec Spring Boot 3, le paquetage est
> `jakarta.validation.constraints` (même annotations).

## 5. Repositories (`repository`)

| Règle | Exemple | Source |
|---|---|---|
| Interface qui étend `JpaRepository<Entite, Long>`, sans implémentation | `public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {}` | JPA-04, THY-01 |
| Nom : `<Entite>Repository` | `StageRepository` | JPA-04 |
| **Méthodes requêtes** (priorité) | `List<Etudiant> findByEncadrant(Enseignant e);` | JPA-05, JPA-09 |
| Recherche paginée avec `Like` + `Pageable` | `Page<Etudiant> findByNomLike(String mc, Pageable pageable);` | THY-04 §3 |
| `@Query` en JPQL avec paramètre nommé + `@Param` quand le nom de méthode ne suffit pas | `@Query("select s from Stage s where s.entreprise.nom like %:x%")` | JPA-04 §7 |
| Mise à jour : `@Query` + `@Modifying` + `@Transactional` (`jakarta.transaction`) | `mettreAJourStatut(...)` | JPA-04 §11 |
| Commentaire `//` au-dessus de chaque méthode personnalisée | `// Retourner la page des étudiants selon une recherche par nom` | THY-04 §3 |

Le `"%"+mc+"%"` du `Like` est construit **par l'appelant** (THY-04 §4).

## 6. Couche service (`service`)

Ce que montre le cours :
- IOC-TP : une interface **`ICandidatMetier`** et son implémentation **`CandidatMetierImpl`**,
  annotée `@Service`, avec `@Autowired` sur l'attribut de la couche inférieure (IOC-TP §25).
  Même chose pour le DAO : `IProduitDao` / `ProduitDaoImpl` (JPA-03).
- C-PERS « Approche 2 » : `@Service public class ClientService` avec `@Autowired private ClientRepository clientRepo;`.
- C-ARCHI : architecture multi-couches **Controllers → Services → Repositories** (Spring Boot).
- Dans les TP Thymeleaf, le contrôleur appelle directement le repository. L'énoncé demande des
  services (Étudiant 3), donc **on passe toujours par un service**.

Règle retenue (forme interface + `Impl` vue en IOC-TP et JPA-03, préfixe `I`) :

```java
public interface IEtudiantService
{
    Etudiant ajouterEtudiant(Etudiant e);
    List<Etudiant> listerEtudiants();
    Page<Etudiant> chercherEtudiants(String mc, int page, int taille);
    Etudiant getEtudiant(Long id);
    Etudiant modifierEtudiant(Etudiant e);
    void supprimerEtudiant(Long id);
}

@Service
public class EtudiantServiceImpl implements IEtudiantService
{
    @Autowired // pour l'injection de dépendances
    private EtudiantRepository etudiantRepos;
    ...
}
```

- Nom de paquetage ❓ : `service` (proposé, comme « Controllers → Services → Repositories » dans C-ARCHI)
  ou `metier` (IOC-TP).
- Méthodes nommées par un **verbe français** : `ajouter…`, `lister…`, `chercher…`, `modifier…`,
  `supprimer…`, `affecter…`, `valider…`.
- Lecture par id : `findById(id).orElse(null)` (THY-05 §6).
- Les interfaces sont écrites **dès M1**, pour que SSR et REST avancent sans attendre l'implémentation.

## 7. Contrôleurs MVC — SSR (`controller`)

Modèle : `ProduitController` (THY-01..07).

```java
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/etudiant") // nom logique dans l'URL pour accéder au contrôleur
public class EtudiantController
{
    @Autowired // pour l'injection de dépendances
    private IEtudiantService etudiantService;

    // nom logique pour accéder à l'action "index" ou méthode "index"
    @RequestMapping (value = "/index")
    public String index (Model model,
            // paramètre pour le numéro de la page (0 par défaut)
            @RequestParam (name="page" , defaultValue ="0") int p,
            // paramètre "motCle"
            @RequestParam (name="motCle", defaultValue="") String mc)
    { ... return "etudiants"; }
}
```

| Règle | Source |
|---|---|
| `@Controller` + `@RequestMapping(value = "/<entite>")` sur la classe | THY-01 §17 |
| Injection **par attribut** avec `@Autowired` (pas par constructeur) | THY-01, IOC-TP §25 |
| `@RequestMapping(value="/form", method=RequestMethod.GET)` — **pas** de `@GetMapping`/`@PostMapping` | THY-04 §8, THY-05 |
| Actions standard : `index` (liste paginée + recherche), `form`, `save`, `edit`, `update`, `delete` | THY-03..05 |
| Données vers la vue : `model.addAttribute("nom", valeur)` | THY-01 §21 |
| Pagination : `PageRequest.of(p, 6)`, tableau `int[] pages`, attributs `pages`, `pageEtudiants`, `pageCourante`, `motCle` | THY-03, THY-04 §4 |
| Formulaire : `model.addAttribute("etudiant", new Etudiant())` puis `return "formEtudiant";` | THY-04 §8 |
| Enregistrement : `save(Model model, @Valid Etudiant etudiant, BindingResult bindingResult)` ; si `hasErrors()` on renvoie le formulaire | THY-04 §21 |
| Après enregistrement : `return "redirect:index";` ou page `confirmation` | THY-04 §17, §21 |
| Suppression : `delete(Long id, int page, String motCle)` puis `return "redirect:index?page="+page+"&motCle="+motCle;` | THY-05 §3 |
| Listes de `select` (ex. entreprises) placées dans le `Model` avant d'afficher le formulaire | THY-07 §4 |
| Pas d'objet de formulaire séparé : on lie **directement l'entité** | THY-04..07 |

## 8. Contrôleurs REST, DTO et CSR — ⚠️ HORS COURS

Le cours ne montre ni `@RestController`, ni DTO, ni client CSR. C-IOC cite seulement
`@Controller / @RestController : (pour la couche web)`. L'énoncé les exige (Étudiant 2).
On reste au plus simple et on garde le même style que les contrôleurs MVC :

- Paquetage `web` ❓ (ou `controller.api`) ; classe `<Entite>RestController`.
- `@RestController` + `@RequestMapping(value = "/api/<entites>")`.
- Même style d'annotations : `@RequestMapping(value="/{id}", method=RequestMethod.GET)`,
  `@PathVariable`, `@RequestBody`. Injection par `@Autowired` **du service** (jamais du repository).
- Retour : on renvoie directement l'objet ou la liste (`List<EtudiantDTO>`), sans `ResponseEntity`,
  sauf quand il faut un code HTTP (404 si non trouvé, 201 à la création).
- **DTO** : classes simples dans `dto` (`EtudiantDTO`), même style que les entités (attributs
  `private`, getters/setters manuels, constructeur vide). Ils servent à couper les relations
  bidirectionnelles qui feraient boucler la sérialisation JSON.
- **Mapping DTO** : à la main, par une méthode statique dans le DTO
  (`public static EtudiantDTO fromEntity(Etudiant e)`). Pas de MapStruct ni de ModelMapper.
- **Client CSR** : pages HTML + JavaScript natif (`fetch`) dans `csr/`, à la racine du dépôt, avec le même
  Bootstrap 3.3.7, sans framework ni build npm. Il est servi par **un autre serveur** (port 8081) et ne
  connaît que l'API : son adresse est dans `csr/config.js`. L'API autorise le client avec `cors.origines`.
- **Sécurité de l'API** : approche *Stateless* de l'atelier 06 partie 02 (jeton JWT, paquetage `security`).
- **Gestion globale des erreurs** ❓ (confiée à Tasnime/Amina) : non vue en cours. Proposition :
  une seule classe `@ControllerAdvice` simple, plus une page `error.html` (nom cherché par Spring Boot) côté SSR.

## 9. Templates Thymeleaf

| Règle | Source |
|---|---|
| `<html xmlns:th="http://www.thymeleaf.org" xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout" layout:decorate="~{layout}">` | THY-06 §4 |
| Un `layout.html` commun : `<header>` avec `navbar navbar-default`, `<section layout:fragment="content">`, `<footer class="navbar-fixed-bottom">` | THY-06 §3 |
| Contenu de chaque page dans `<div layout:fragment="content">` | THY-06 §4 |
| **Bootstrap 3.3.7 en local** : `href="../static/css/bootstrap.min.css" th:href="@{/css/bootstrap.min.css}"` (pas de CDN) | THY-02 §3-4 |
| CSS perso `mon_style.css` : classes `.red { color: red; }` et `.spacer { margin-top: 40px }` | THY-02 §13, THY-04 §24 |
| Listes : `<table class="table table-striped">`, `<tr th:each="e:${pageEtudiants.content}">`, `<td th:text="${e.nom}">` | THY-02, THY-03 |
| Recherche : `<form th:action="@{index}" method="get">` + `<input name="motCle" th:value="${motCle}"/>` + `btn btn-primary` | THY-04 §2 |
| Pagination : `<ul class="nav nav-pills">`, `<li th:each="p:${pages}" th:class="${p==pageCourante}?active:''">`, lien `@{index(page=${p}, motCle=${motCle})}` | THY-03, THY-04 §6 |
| Formulaires : bloc `col-md-6 col-sm-6 col-xs-12 spacer col-md-offset-3` > `panel panel-default` > `panel-heading` / `panel-body` / `panel-footer` | THY-04 §10 |
| `<form th:action="@{save}" method="post" th:object="${etudiant}">`, `form-group`, `control-label`, `form-control`, `th:field="*{nom}"` | THY-04 §10 |
| Erreurs : `<span class="red" th:errors="*{nom}"></span>` | THY-04 §23 |
| `select` : `<select class="form-control" th:field="*{entreprise}"><option th:each="c:${entreprises}" th:value="${c.id}" th:text="${c.nom}"/></select>` | THY-07 §2 |
| Checkbox : `<input type="checkbox" th:field="*{valide}" th:checked="*{valide}"/>` ; radio en lecture : `disabled` | THY-07 §11, §14 |
| Suppression avec confirmation JS : `onclick="return confirm('Confirmez vous la suppression ...?')"` | THY-05 §2 |
| Liens d'action : `th:href="@{edit(id=${e.id})}"` (chemins **relatifs** au contrôleur) | THY-05 |
| Noms de fichiers : `etudiants.html` (liste), `formEtudiant.html`, `editEtudiant.html`, `confirmation.html` | THY-01, THY-04, THY-05 |

> Remarque : dans THY-06, `layout.html` pointe vers `css/style.css` alors que les pages utilisent
> `mon_style.css`. On garde **un seul fichier SSR, `mon_style.css`**, et des liens absolus `@{/css/...}`.
> Les pages CSR chargent `mon_style.css` puis `csr.css`, qui contient leur style propre.

## 10. `application.properties`

Modèle : THY-01 §8, C-PERS « Configuration du fichier application.properties ».

```properties
#database Configuration:
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/gestion-stages?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
#Hibernate Configuration:
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
#spring.main.banner-mode=off
spring.jpa.properties.hibernate.enable_lazy_load_no_trans=true
```

- `createDatabaseIfNotExist=true` (THY-01) : pas besoin de créer la base dans phpMyAdmin.
- `ddl-auto=update` en développement (THY-02 §11, C-PERS) ; `create` seulement pour réinitialiser.
- Driver : `com.mysql.cj.jdbc.Driver` parce qu'on garde `mysql-connector-j` (§2). Le TP écrit
  `com.mysql.jdbc.Driver`, qui correspond au vieux connecteur 5.1.6.
- Les commentaires commencent par `#` et gardent les titres du cours (`#database Configuration:`).

## 11. Données de démonstration

Le cours insère ses données dans le `main` de la classe `@SpringBootApplication`
(`contexte.getBean(XRepository.class)` puis `save(...)`), voir JPA-06 §7 et THY-01 §23.
On garde cette façon de faire pour le jeu d'essai. Comme `ddl-auto=update` réinsère les données à
chaque démarrage (THY-02 §12), on n'insère que si `count() == 0`.

## 12. Nommage, commentaires, style

- **Tout en français** : classes (`Etudiant`, `Enseignant`, `Entreprise`, `Stage`, `Reunion`,
  `Observation`, `EtapeStage`, `Livrable`), attributs, méthodes, vues, URL, messages.
  Pas d'accents dans les identifiants Java (`Reunion`, pas `Réunion`) ; accents dans les libellés HTML.
- Attributs de repository/service nommés comme en TP : `produitRepos` → `etudiantRepos`, `etudiantService`.
- Variables courtes comme en TP : `p`, `pg`, `mc`, `lp`.
- **Commentaires `//` en français** au-dessus de chaque étape, au ton du TP :
  `// récupérer la page numero "p" (de taille 6)`, `// placer la liste dans le "Model"`.
- Accolades : le style des TP mélange les deux. On choisit **l'accolade ouvrante à la ligne pour les
  classes et les méthodes**, comme dans `ProduitController` et `Categorie`.
- Pas de `Optional` chaîné, de streams compliqués ni de `var`. On écrit des boucles `for` simples
  comme en TP (THY-03 §9).

## 13. Gestion des erreurs et validation

- Validation de formulaire : Bean Validation dans l'entité + `@Valid` + `BindingResult` (THY-04 §21).
- Objet introuvable : `findById(id).orElse(null)` puis test `if (x != null)` (THY-05, JPA-06).
- Suppression bloquée par une clé étrangère : on la règle par la cascade adaptée (JPA-06 §14) ou en
  détachant les enfants (JPA-09 §8c).
- Le reste (pages d'erreur, `@ControllerAdvice`) est ⚠️ HORS COURS, voir §8.

## 14. Tests — partiellement hors cours

- Vu en classe : JUnit 5, `@Test`, `@BeforeAll`, `assertTrue(...)`, classe `XxxTest` dans
  `src/test/java`, même paquetage que la classe testée, lancement par `mvn test` (MVN-03 §5-10).
- ⚠️ Tests de persistance (exigés par l'énoncé) : `@SpringBootTest` (fourni par
  `spring-boot-starter-test`, présent dans le pom de IOC-TP §48) + `@Autowired` du repository +
  `assertTrue`, dans le même style. On ne prend pas Mockito.

## 15. Docker — ⚠️ HORS COURS (exigé par l'énoncé)

- Un `Dockerfile` minimal : image `eclipse-temurin:17-jre` et copie du jar produit par `mvn package`
  (MVN-03 §16).
- Un `docker-compose.yml` avec trois services : `mysql:8`, l'application et le client CSR (`nginx`). L'URL de la base est
  passée par variable d'environnement (`SPRING_DATASOURCE_URL`), donc `application.properties` reste
  celui de XAMPP pour le développement.
- Pas de multi-stage, de profils Spring ni d'orchestration.

---

## Points à valider (❓)

1. **Authentification des 3 acteurs** (admin, enseignant, étudiant) : **Spring Security, approche
   Stateful** de l'atelier 06 partie 01 (`SecurityConfig`, `WebMVCConfig`, utilisateurs
   en base avec `jdbcAuthentication`) pour le SSR, et approche Stateless (JWT) de la partie 02 pour l'API. Le login, le mot de passe et le rôle sont dans l'entité `Personne`. Les rôles sont vérifiés avec `@Secured`, et
   `VerificationAcces` vérifie que chacun n'accède qu'à ses propres données.
2. **Paquetage racine** : `spring.stages` (groupe `dev.spring`, artifact `gestion-stages`) ?
3. **Couche service** : paquetage `service` avec `IXxxService` / `XxxServiceImpl` ? (ou `metier`)
4. **Driver MySQL** : `mysql-connector-j` par défaut (recommandé) plutôt que `5.1.6` ?
5. **Spring Boot 3.5.5** (IOC-TP) plutôt que 3.1.5 (THY-01) ?
6. **Client CSR** : JavaScript natif + `fetch` dans `csr/`, sur un serveur séparé. Un client Angular ou
   Flutter peut le remplacer sans modifier l'API.
7. **Héritage `Personne`** : `JOINED` (une table `personne`, complétée par `etudiant` et `enseignant`).
