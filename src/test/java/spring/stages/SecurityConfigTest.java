package spring.stages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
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

	@Test
	void sansAuthentification_redirigeVersLogin() throws Exception
	{
		for (String url : new String[] { "/", "/admin/etudiant/index", "/enseignant/etudiants",
				"/csr/index.html", "/api/etudiants" })
			mockMvc.perform(get(url)).andExpect(redirectedUrlPattern("**/login"));
		mockMvc.perform(get("/login")).andExpect(status().isOk());
		mockMvc.perform(get("/css/mon_style.css")).andExpect(status().isOk());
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
		mockMvc.perform(get("/api/statistiques").session(session)).andExpect(status().isOk());
		mockMvc.perform(get("/enseignant/etudiants").session(session)).andExpect(status().isForbidden());
	}

	@Test
	void enseignant_nAgitQuEnSonNom() throws Exception
	{
		MockHttpSession session = connecter("prof.test");
		assertEquals(enseignant.getId(), session.getAttribute("idUtilisateur"));
		mockMvc.perform(get("/enseignant/etudiants").session(session)).andExpect(status().isOk());
		mockMvc.perform(get("/admin/etudiant/index").session(session)).andExpect(status().isForbidden());
		mockMvc.perform(get("/api/enseignants/" + enseignant.getId() + "/etudiants").session(session))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/enseignants/999999/etudiants").session(session)).andExpect(status().isForbidden());
		mockMvc.perform(get("/api/reunions").param("idEnseignant", "999999").param("idStage", "1").session(session))
				.andExpect(status().isForbidden());
	}

	@Test
	void etudiant_neVoitQueSesDonnees() throws Exception
	{
		MockHttpSession session = connecter("etu.test");
		mockMvc.perform(get("/api/etudiants/" + etudiant.getId()).session(session)).andExpect(status().isOk());
		// son propre stage : accès autorisé, mais il n'en a pas encore
		mockMvc.perform(get("/api/etudiants/" + etudiant.getId() + "/stage").session(session))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/etudiants/" + autreEtudiant.getId()).session(session))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/etudiants/" + autreEtudiant.getId() + "/stage").session(session))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Accès refusé"));
		mockMvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"Pirate\",\"prenom\":\"Test\",\"email\":\"pirate@iit.tn\",\"matricule\":\"MATX1\",\"niveau\":\"GLID3\"}").session(session))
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
