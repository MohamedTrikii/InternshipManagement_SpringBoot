package spring.stages;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import java.util.Date;

import jakarta.persistence.EntityManager;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;

// authentification, rôles et déconnexion avec la vraie configuration de sécurité
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityConfigTest
{
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private IPersonneService personneService;

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private EntityManager em;

	private Etudiant etudiant;
	private Etudiant autreEtudiant;
	private Enseignant enseignant;

	@BeforeEach
	void creerComptes()
	{
		personneService.ajouterAdmin();
		etudiant = etudiantService.ajouterEtudiant(
				new Etudiant("Test", "Etudiant", "etu.test@iit.tn", "50000001", "T001", "GLID3"));
		autreEtudiant = etudiantService.ajouterEtudiant(
				new Etudiant("Test", "Autre", "autre.test@iit.tn", "50000002", "T002", "GLID3"));
		enseignant = enseignantService.ajouterEnseignant(
				new Enseignant("Test", "Prof", "prof.test@iit.tn", "20000001", "Assistant", "Informatique"));
		// l'authentification lit la base en JDBC : écrire les données avant
		em.flush();
	}

	// s'authentifier puis ouvrir la page d'accueil, comme le navigateur
	private MockHttpSession connecter(String login) throws Exception
	{
		MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
				.param("username", login).param("password", login))
				.andExpect(redirectedUrl("/accueil"))
				.andReturn().getRequest().getSession();
		mockMvc.perform(get("/accueil").session(session)).andExpect(status().isOk());
		return session;
	}

	// se connecter à l'API, comme le client CSR
	private String connecterApi(String login) throws Exception
	{
		String reponse = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"" + login + "\",\"password\":\"" + login + "\"}"))
				.andExpect(status().isOk())
				.andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"))
				.andReturn().getResponse().getContentAsString();
		return "Bearer " + JsonPath.read(reponse, "$.token");
	}

	@Test
	void sansAuthentification_redirigeVersLogin() throws Exception
	{
		for (String url : new String[] { "/", "/admin/etudiant/index", "/enseignant/etudiants" })
			mockMvc.perform(get(url)).andExpect(redirectedUrlPattern("**/login"));
		// l'API répond en JSON, sans redirection
		mockMvc.perform(get("/api/etudiants")).andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.statut").value(401));
		mockMvc.perform(get("/login")).andExpect(status().isOk());
		mockMvc.perform(get("/css/mon_style.css")).andExpect(status().isOk());
	}

	@Test
	void api_refuseUnMauvaisLoginEtUnJetonInvalide() throws Exception
	{
		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"admin\",\"password\":\"faux\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Login ou mot de passe incorrect"));
		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest());
		personneService.getPersonne("etu.test").setActived(false);
		em.flush();
		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"etu.test\",\"password\":\"etu.test\"}"))
				.andExpect(status().isUnauthorized());

		// jeton dont la signature est modifiée, et session SSR sans jeton
		String jeton = connecterApi("admin");
		mockMvc.perform(get("/api/statistiques").header("Authorization", jeton)).andExpect(status().isOk());
		mockMvc.perform(get("/api/statistiques").header("Authorization", jeton.substring(0, jeton.lastIndexOf('.') + 1) + "faux"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/statistiques").session(connecter("admin"))).andExpect(status().isUnauthorized());
	}

	@Test
	void cors_autoriseSeulementLeServeurCsr() throws Exception
	{
		// requête "preflight" envoyée par le navigateur avant l'appel
		mockMvc.perform(options("/api/statistiques").header("Origin", "http://localhost:8081")
				.header("Access-Control-Request-Method", "GET").header("Access-Control-Request-Headers", "authorization"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8081"));
		mockMvc.perform(options("/api/statistiques").header("Origin", "http://site-inconnu.tn")
				.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}

	@Test
	void etudiant_lienVersLeServeurCsr() throws Exception
	{
		mockMvc.perform(get("/accueil").session(connecter("etu.test")))
				.andExpect(content().string(containsString("href=\"http://localhost:8081\"")));
	}

	@Test
	void mauvaisMotDePasse_refuse() throws Exception
	{
		mockMvc.perform(post("/login").param("username", "admin").param("password", "faux"))
				.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void compteDesactive_refuse() throws Exception
	{
		personneService.getPersonne("etu.test").setActived(false);
		em.flush();
		mockMvc.perform(post("/login").param("username", "etu.test").param("password", "etu.test"))
				.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void admin_accedeSeulementAuxPagesAdmin() throws Exception
	{
		MockHttpSession session = connecter("admin");
		assertEquals("ADMIN", session.getAttribute("profil"));
		mockMvc.perform(get("/admin/etudiant/index").session(session)).andExpect(status().isOk());
		mockMvc.perform(get("/api/statistiques").header("Authorization", connecterApi("admin"))).andExpect(status().isOk());
		mockMvc.perform(get("/enseignant/etudiants").session(session)).andExpect(status().isForbidden());
	}

	@Test
	void enseignant_nAgitQuEnSonNom() throws Exception
	{
		MockHttpSession session = connecter("prof.test");
		assertEquals(enseignant.getId(), session.getAttribute("idUtilisateur"));
		mockMvc.perform(get("/enseignant/etudiants").session(session)).andExpect(status().isOk());
		mockMvc.perform(get("/admin/etudiant/index").session(session)).andExpect(status().isForbidden());
		String jeton = connecterApi("prof.test");
		mockMvc.perform(get("/api/enseignants/" + enseignant.getId() + "/etudiants").header("Authorization", jeton))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/enseignants/999999/etudiants").header("Authorization", jeton)).andExpect(status().isForbidden());
		mockMvc.perform(get("/api/reunions").param("idEnseignant", "999999").param("idStage", "1").header("Authorization", jeton))
				.andExpect(status().isForbidden());
	}

	@Test
	void etudiant_neVoitQueSesDonnees() throws Exception
	{
		String jeton = connecterApi("etu.test");
		mockMvc.perform(get("/api/etudiants/" + etudiant.getId()).header("Authorization", jeton)).andExpect(status().isOk());
		// son propre stage : accès autorisé, mais il n'en a pas encore
		mockMvc.perform(get("/api/etudiants/" + etudiant.getId() + "/stage").header("Authorization", jeton))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/etudiants/" + autreEtudiant.getId()).header("Authorization", jeton))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/etudiants/" + autreEtudiant.getId() + "/stage").header("Authorization", jeton))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Accès refusé"));
		mockMvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"Pirate\",\"prenom\":\"Test\",\"email\":\"pirate@iit.tn\",\"matricule\":\"MATX1\",\"niveau\":\"GLID3\"}").header("Authorization", jeton))
				.andExpect(status().isForbidden());
	}

	@Test
	void admin_donneLoginEtMotDePasseAuNouvelEtudiant() throws Exception
	{
		MockHttpSession admin = connecter("admin");
		mockMvc.perform(post("/admin/etudiant/save").session(admin)
				.param("matricule", "T010").param("nom", "Nouveau").param("prenom", "Etudiant")
				.param("username", "nouveau").param("password", "secret1"))
				.andExpect(status().isOk()).andExpect(view().name("confirmationEtudiant"));
		em.flush();
		mockMvc.perform(post("/login").param("username", "nouveau").param("password", "secret1"))
				.andExpect(redirectedUrl("/accueil"));

		// login déjà pris ou absent : le formulaire est réaffiché
		mockMvc.perform(post("/admin/etudiant/save").session(admin)
				.param("matricule", "T011").param("nom", "Autre").param("prenom", "Etudiant")
				.param("username", "nouveau").param("password", "secret2"))
				.andExpect(view().name("formEtudiant"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "username"));
		mockMvc.perform(post("/admin/etudiant/save").session(admin)
				.param("matricule", "T011").param("nom", "Autre").param("prenom", "Etudiant"))
				.andExpect(view().name("formEtudiant"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "username", "password"));
	}

	@Test
	void admin_donneLoginEtMotDePasseAuNouvelEnseignant() throws Exception
	{
		MockHttpSession admin = connecter("admin");
		mockMvc.perform(post("/admin/enseignant/save").session(admin)
				.param("nom", "Nouveau").param("prenom", "Prof")
				.param("username", "nouveau.prof").param("password", "secret1"))
				.andExpect(view().name("confirmationEnseignant"));
		em.flush();
		MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
				.param("username", "nouveau.prof").param("password", "secret1"))
				.andExpect(redirectedUrl("/accueil")).andReturn().getRequest().getSession();
		mockMvc.perform(get("/accueil").session(session)).andExpect(status().isOk());
		assertEquals("ENSEIGNANT", session.getAttribute("profil"));

		// login déjà pris : le formulaire est réaffiché
		mockMvc.perform(post("/admin/enseignant/save").session(admin)
				.param("nom", "Autre").param("prenom", "Prof")
				.param("username", "nouveau.prof").param("password", "secret2"))
				.andExpect(view().name("formEnseignant"))
				.andExpect(model().attributeHasFieldErrors("enseignant", "username"));
	}

	@Test
	void inscription_creeUnCompteEtudiantSansToucherAuxAutres() throws Exception
	{
		mockMvc.perform(get("/inscription")).andExpect(status().isOk());
		// le message de confirmation est visible sans être connecté
		mockMvc.perform(get("/login?inscription")).andExpect(status().isOk());
		// id et rôle ajoutés à la main : ils sont ignorés
		mockMvc.perform(post("/inscription")
				.param("id", etudiant.getId().toString()).param("role", "ADMIN")
				.param("matricule", "T020").param("nom", "Inscrit").param("prenom", "Etudiant")
				.param("username", "inscrit").param("password", "secret1"))
				.andExpect(redirectedUrl("/login?inscription"));
		em.flush();
		assertEquals("Test", etudiantService.getEtudiant(etudiant.getId()).getNom());

		MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
				.param("username", "inscrit").param("password", "secret1"))
				.andExpect(redirectedUrl("/accueil")).andReturn().getRequest().getSession();
		mockMvc.perform(get("/accueil").session(session)).andExpect(status().isOk());
		assertEquals("ETUDIANT", session.getAttribute("profil"));
		mockMvc.perform(get("/admin/etudiant/index").session(session)).andExpect(status().isForbidden());
	}

	@Test
	void inscription_refuseLoginOuMatriculeDejaPris() throws Exception
	{
		mockMvc.perform(post("/inscription")
				.param("matricule", "T001").param("nom", "Pirate").param("prenom", "Test")
				.param("username", "admin").param("password", "secret1"))
				.andExpect(view().name("formInscription"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "matricule"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "username"));
		assertEquals("admin", personneService.getPersonne("admin").getPassword());
	}

	@Test
	void admin_affectePuisRetireLEncadrant() throws Exception
	{
		MockHttpSession admin = connecter("admin");
		String idEtudiant = etudiant.getId().toString();
		String idEnseignant = enseignant.getId().toString();
		mockMvc.perform(post("/admin/etudiant/affecter").session(admin)
				.param("id", idEtudiant).param("encadrant", idEnseignant))
				.andExpect(redirectedUrl("index"));
		em.flush();
		em.clear();
		assertEquals(enseignant.getId(), etudiantService.getEtudiant(etudiant.getId()).getEncadrant().getId());

		// l'encadrant actuel est sélectionné, et l'option "Non affecté" est proposée
		mockMvc.perform(get("/admin/etudiant/affectation").param("id", idEtudiant).session(admin))
				.andExpect(content().string(containsString("<option value=\"\">Non affecté</option>")))
				.andExpect(content().string(matchesPattern(
						"(?s).*<option[^>]*value=\"" + idEnseignant + "\"[^>]*selected=\"selected\".*")));

		mockMvc.perform(post("/admin/etudiant/affecter").session(admin)
				.param("id", idEtudiant).param("encadrant", ""))
				.andExpect(redirectedUrl("index"));
		em.flush();
		em.clear();
		assertNull(etudiantService.getEtudiant(etudiant.getId()).getEncadrant());
	}

	// stage enregistré en base pour l'étudiant de test
	private Stage creerStage()
	{
		Entreprise entreprise = new Entreprise();
		entreprise.setNom("Entreprise Test");
		em.persist(entreprise);
		Stage stage = new Stage();
		stage.setSujet("Stage de test");
		stage.setDateDebut(new Date());
		stage.setDateFin(new Date());
		stage.setStatut(Stage.EN_ATTENTE);
		stage.setEtudiant(etudiant);
		stage.setEntreprise(entreprise);
		em.persist(stage);
		em.flush();
		em.clear();
		return stage;
	}

	@Test
	void admin_retireLEtudiantDUnStage() throws Exception
	{
		Stage stage = creerStage();
		MockHttpSession admin = connecter("admin");
		String id = stage.getId().toString();
		// l'étudiant actuel est sélectionné, et l'option "Non affecté" est proposée
		mockMvc.perform(get("/admin/stage/edit").param("id", id).session(admin))
				.andExpect(content().string(containsString("<option value=\"\">Non affecté</option>")))
				.andExpect(content().string(matchesPattern(
						"(?s).*<option[^>]*value=\"" + etudiant.getId() + "\"[^>]*selected=\"selected\".*")));

		mockMvc.perform(post("/admin/stage/update").session(admin)
				.param("id", id).param("sujet", "Stage de test").param("statut", "EN_ATTENTE")
				.param("etudiant", "").param("entreprise", stage.getEntreprise().getId().toString())
				.param("dateDebut", "2026-02-01").param("dateFin", "2026-05-31"))
				.andExpect(view().name("confirmationStage"))
				.andExpect(content().string(containsString("Non affecté")));
		em.flush();
		em.clear();
		assertNull(em.find(Stage.class, stage.getId()).getEtudiant());
		assertNull(etudiantService.getEtudiant(etudiant.getId()).getStage());
		em.clear();

		// la liste s'affiche, et le stage sans étudiant peut être supprimé
		mockMvc.perform(get("/admin/stage/index").session(admin))
				.andExpect(status().isOk()).andExpect(content().string(containsString("Non affecté")));
		mockMvc.perform(get("/admin/stage/delete").session(admin).param("id", id).param("page", "1"))
				.andExpect(status().is3xxRedirection());
		em.flush();
		em.clear();
		assertNull(em.find(Stage.class, stage.getId()));
	}

	@Test
	void admin_supprimeUnStageSansSuivi() throws Exception
	{
		Stage stage = creerStage();

		mockMvc.perform(get("/admin/stage/delete").session(connecter("admin"))
				.param("id", stage.getId().toString()).param("page", "1"))
				.andExpect(status().is3xxRedirection());
		em.flush();
		em.clear();
		assertNull(em.find(Stage.class, stage.getId()));
		// l'étudiant est conservé, sans stage
		assertNull(etudiantService.getEtudiant(etudiant.getId()).getStage());
	}

	@Test
	void pagination_commenceParUn() throws Exception
	{
		MockHttpSession admin = connecter("admin");
		for (String liste : new String[] { "etudiant", "enseignant", "entreprise", "stage" })
			for (String url : new String[] { "/index", "/index?page=0", "/index?page=1" })
				mockMvc.perform(get("/admin/" + liste + url).session(admin))
						.andExpect(status().isOk())
						.andExpect(model().attribute("pageCourante", 1));
		// la page courante n'est pas un lien
		mockMvc.perform(get("/admin/etudiant/index").param("motCle", "Test").session(admin))
				.andExpect(content().string(containsString("<a>1</a>")))
				.andExpect(content().string(not(containsString("index?page=1"))));
		// 7 étudiants au total : 6 dans la page 1 et 1 dans la page 2
		for (int i = 3; i <= 7; i++)
			etudiantService.ajouterEtudiant(
					new Etudiant("Test", "Etudiant" + i, "pagination" + i + "@iit.tn", "5000000" + i, "T00" + i, "GLID3"));
		mockMvc.perform(get("/admin/etudiant/index").param("motCle", "Test").param("page", "2").session(admin))
				.andExpect(model().attribute("pages", new int[] { 1, 2 }))
				.andExpect(result -> assertEquals(1, ((Page<?>) result.getModelAndView().getModel()
						.get("pageEtudiants")).getNumberOfElements()));
	}

	@Test
	void deconnexion_fermeLaSession() throws Exception
	{
		MockHttpSession session = connecter("admin");
		mockMvc.perform(get("/logout").session(session)).andExpect(redirectedUrl("/login?logout"));
		assertEquals(true, session.isInvalid());
	}

	@Test
	void compteSuitLaPersonne() throws Exception
	{
		assertEquals(etudiant.getId(), personneService.getPersonne("etu.test").getId());
		etudiantService.supprimerEtudiant(etudiant.getId());
		assertNull(personneService.getPersonne("etu.test"));
	}

	@Test
	void modification_conserveLeCompte() throws Exception
	{
		MockHttpSession admin = connecter("admin");
		em.clear();
		// le formulaire de modification ne contient pas le compte ; un rôle ajouté à la main est ignoré
		mockMvc.perform(post("/admin/etudiant/update").session(admin)
				.param("id", etudiant.getId().toString()).param("matricule", "T001")
				.param("nom", "Modifie").param("prenom", "Etudiant").param("role", "ADMIN"))
				.andExpect(view().name("confirmationEtudiant"));
		em.flush();
		em.clear();
		assertEquals("Modifie", etudiantService.getEtudiant(etudiant.getId()).getNom());
		assertEquals("ETUDIANT", personneService.getPersonne("etu.test").getRole());
		connecter("etu.test");
	}
}
