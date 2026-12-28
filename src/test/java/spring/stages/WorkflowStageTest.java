package spring.stages;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.security.JwtUtil;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;
import spring.stages.service.IStageService;

// workflow du stage : EN_ATTENTE -> EN_COURS -> TERMINE, ou ANNULE
// sans @Transactional pour que chaque requête enregistre vraiment dans la base
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:workflow;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class WorkflowStageTest
{
	private static int numero = 100;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private IPersonneService personneService;

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IEntrepriseService entrepriseService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeStageService;

	private Enseignant encadrant;
	private Entreprise entreprise;
	private Etudiant etudiant;

	@BeforeEach
	void preparer()
	{
		numero++;
		if (!personneService.loginExiste("admin"))
			personneService.ajouterAdmin();
		encadrant = enseignantService.ajouterEnseignant(
				new Enseignant("Prof", "Test", "prof" + numero + "@iit.tn", "20000000", "Assistant", "Informatique"));
		etudiant = new Etudiant("Etu", "Test", "etu" + numero + "@iit.tn", "50000000", "WF" + numero, "GLID3");
		etudiant.setEncadrant(encadrant);
		etudiant = etudiantService.ajouterEtudiant(etudiant);
		entreprise = new Entreprise();
		entreprise.setNom("Entreprise Test");
		entreprise = entrepriseService.ajouterEntreprise(entreprise);
	}

	private Long creerStage(Etudiant e, String statut)
	{
		Stage s = new Stage();
		s.setSujet("Stage de test");
		s.setDateDebut(new Date());
		s.setDateFin(new Date());
		s.setStatut(statut);
		s.setEtudiant(e);
		s.setEntreprise(entreprise);
		return stageService.ajouterStage(s).getId();
	}

	private Long declarerEtape(Long idStage)
	{
		EtapeStage et = new EtapeStage();
		et.setLibelle("Conception");
		et.setAvancement(100);
		et.setStage(stageService.getStage(idStage));
		return etapeStageService.declarerAvancement(et).getId();
	}

	private String statut(Long idStage)
	{
		return stageService.getStage(idStage).getStatut();
	}

	private String jeton(String login)
	{
		return "Bearer " + jwtUtil.genererJeton(personneService.getPersonne(login));
	}

	private MockHttpSession connecter(String login) throws Exception
	{
		MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
				.param("username", login).param("password", login)).andReturn().getRequest().getSession();
		mockMvc.perform(get("/accueil").session(session));
		return session;
	}

	// action de l'administrateur ou de l'encadrant sur l'API
	private ResultActions action(String action, Long idStage, String login) throws Exception
	{
		return mockMvc.perform(put("/api/stages/" + idStage + "/" + action)
				.param("idEnseignant", encadrant.getId().toString()).header("Authorization", jeton(login)));
	}

	@Test
	void parcoursComplet_enAttente_enCours_termine() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_ATTENTE);
		action("demarrer", id, "admin").andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));

		// aucune étape, puis une étape non validée
		action("terminer", id, "prof" + numero).andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(containsString("aucune étape")));
		Long idEtape = declarerEtape(id);
		action("terminer", id, "prof" + numero).andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(containsString("Conception")));

		etapeStageService.validerEtape(idEtape);
		action("terminer", id, "prof" + numero).andExpect(status().isOk());
		assertEquals(Stage.TERMINE, statut(id));
	}

	@Test
	void demarrer_demandeUnEtudiantEtUnEncadrant() throws Exception
	{
		Long sansEtudiant = creerStage(null, Stage.EN_ATTENTE);
		action("demarrer", sansEtudiant, "admin").andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(containsString("aucun étudiant")));

		Etudiant seul = etudiantService.ajouterEtudiant(
				new Etudiant("Seul", "Test", "seul" + numero + "@iit.tn", "50000000", "SE" + numero, "GLID3"));
		Long sansEncadrant = creerStage(seul, Stage.EN_ATTENTE);
		action("demarrer", sansEncadrant, "admin").andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(containsString("pas d'encadrant")));
		assertEquals(Stage.EN_ATTENTE, statut(sansEncadrant));
	}

	@Test
	void passagesInterdits_refuses() throws Exception
	{
		Long enAttente = creerStage(null, Stage.EN_ATTENTE);
		Long enCours = creerStage(etudiant, Stage.EN_COURS);
		action("demarrer", enCours, "admin").andExpect(status().isConflict());
		action("annuler", enAttente, "admin").andExpect(status().isOk());
		action("annuler", enCours, "admin").andExpect(status().isOk());
		// un état final ne change plus
		for (String action : new String[] { "demarrer", "annuler" })
		{
			action(action, enCours, "admin").andExpect(status().isConflict());
			action(action, creerStage(null, Stage.TERMINE), "admin").andExpect(status().isConflict());
		}
		action("terminer", enCours, "prof" + numero).andExpect(status().isConflict());
		assertEquals(Stage.ANNULE, statut(enCours));
		action("demarrer", 999999L, "admin").andExpect(status().isNotFound());
	}

	@Test
	void chaqueActionEstReserveeASonRole() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_COURS);
		action("terminer", id, "admin").andExpect(status().isForbidden());
		action("annuler", id, "prof" + numero).andExpect(status().isForbidden());
		action("terminer", id, "etu" + numero).andExpect(status().isForbidden());
		// un enseignant qui n'encadre pas l'étudiant
		Enseignant autre = enseignantService.ajouterEnseignant(
				new Enseignant("Autre", "Test", "autre" + numero + "@iit.tn", "20000000", "Assistant", "Informatique"));
		mockMvc.perform(put("/api/stages/" + id + "/terminer").param("idEnseignant", autre.getId().toString())
				.header("Authorization", jeton("autre" + numero))).andExpect(status().isForbidden());
		mockMvc.perform(post("/enseignant/terminerStage").session(connecter("autre" + numero)).param("id", id.toString()))
				.andExpect(redirectedUrl("etudiants"));
		assertEquals(Stage.EN_COURS, statut(id));
	}

	@Test
	void leStatutEnvoyeParUnFormulaireOuParLApiEstIgnore() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_ATTENTE);
		MockHttpSession admin = connecter("admin");
		mockMvc.perform(post("/admin/stage/update").session(admin).param("id", id.toString())
				.param("sujet", "Sujet modifié").param("statut", "TERMINE").param("etudiant", etudiant.getId().toString())
				.param("entreprise", entreprise.getId().toString())
				.param("dateDebut", "2026-02-01").param("dateFin", "2026-05-31")).andExpect(view().name("confirmationStage"));
		mockMvc.perform(put("/api/stages/" + id).header("Authorization", jeton("admin")).contentType(MediaType.APPLICATION_JSON)
				.content("{\"sujet\":\"Sujet REST\",\"statut\":\"TERMINE\",\"dateDebut\":\"2026-02-01\",\"dateFin\":\"2026-05-31\","
						+ "\"etudiantId\":" + etudiant.getId() + ",\"entrepriseId\":" + entreprise.getId() + "}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
		assertEquals("Sujet REST", stageService.getStage(id).getSujet());
	}

	@Test
	void stageCloture_plusDEtapeNiDeLivrable() throws Exception
	{
		creerStage(etudiant, Stage.ANNULE);
		String url = "/api/etudiants/" + etudiant.getId();
		mockMvc.perform(post(url + "/etapes").header("Authorization", jeton("etu" + numero))
				.contentType(MediaType.APPLICATION_JSON).content("{\"libelle\":\"Tests\",\"avancement\":10}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(containsString("clôturé")));
		mockMvc.perform(post(url + "/livrables").header("Authorization", jeton("etu" + numero))
				.contentType(MediaType.APPLICATION_JSON).content("{\"titre\":\"Doc\",\"lien\":\"https://example.org\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void boutonsSsr_selonLEtat() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_ATTENTE);
		MockHttpSession admin = connecter("admin");
		mockMvc.perform(get("/admin/stage/edit").param("id", id.toString()).session(admin))
				.andExpect(content().string(containsString("Démarrer le stage")))
				.andExpect(content().string(containsString("Annuler le stage")));
		mockMvc.perform(post("/admin/stage/demarrer").param("id", id.toString()).session(admin))
				.andExpect(redirectedUrl("edit?id=" + id)).andExpect(flash().attributeExists("message"));
		mockMvc.perform(post("/admin/stage/demarrer").param("id", id.toString()).session(admin))
				.andExpect(flash().attributeExists("erreurWorkflow"));

		// l'encadrant termine depuis la fiche de suivi
		MockHttpSession prof = connecter("prof" + numero);
		String fiche = "suivi?id=" + etudiant.getId();
		mockMvc.perform(get("/enseignant/" + fiche).session(prof))
				.andExpect(content().string(containsString("Terminer le stage")));
		mockMvc.perform(post("/enseignant/terminerStage").param("id", id.toString()).session(prof))
				.andExpect(redirectedUrl(fiche)).andExpect(flash().attributeExists("erreurWorkflow"));
		etapeStageService.validerEtape(declarerEtape(id));
		mockMvc.perform(post("/enseignant/terminerStage").param("id", id.toString()).session(prof))
				.andExpect(flash().attributeExists("message"));
		mockMvc.perform(get("/enseignant/" + fiche).session(prof))
				.andExpect(content().string(not(containsString("Terminer le stage"))));
		mockMvc.perform(get("/admin/stage/edit").param("id", id.toString()).session(admin))
				.andExpect(content().string(containsString("Ce stage est clôturé")))
				.andExpect(content().string(not(containsString("Annuler le stage"))));
	}
}
