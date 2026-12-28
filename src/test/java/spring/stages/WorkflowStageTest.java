package spring.stages;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import spring.stages.service.WorkflowException;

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
		action("demarrer", id, "prof" + numero).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));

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
	void demarrer_demandeUnEtudiantEtUnEncadrant()
	{
		Long sansEtudiant = creerStage(null, Stage.EN_ATTENTE);
		assertThrows(WorkflowException.class, () -> stageService.demarrerStage(sansEtudiant));

		Etudiant seul = etudiantService.ajouterEtudiant(
				new Etudiant("Seul", "Test", "seul" + numero + "@iit.tn", "50000000", "SE" + numero, "GLID3"));
		Long sansEncadrant = creerStage(seul, Stage.EN_ATTENTE);
		assertThrows(WorkflowException.class, () -> stageService.demarrerStage(sansEncadrant));

		// le démarrage automatique ignore aussi ces deux stages
		stageService.demarrerStagesPrevus();
		assertEquals(Stage.EN_ATTENTE, statut(sansEtudiant));
		assertEquals(Stage.EN_ATTENTE, statut(sansEncadrant));
	}

	@Test
	void demarrageAutomatique_aLaDateDeDebut()
	{
		Long id = creerStage(etudiant, Stage.EN_ATTENTE);
		Stage s = stageService.getStage(id);
		// le stage commence demain : il reste en attente
		s.setDateDebut(new Date(System.currentTimeMillis() + 24 * 3600 * 1000L));
		stageService.modifierStage(s);
		stageService.demarrerStagesPrevus();
		assertEquals(Stage.EN_ATTENTE, statut(id));

		// le stage commence aujourd'hui
		s.setDateDebut(new Date());
		stageService.modifierStage(s);
		assertEquals(1, stageService.demarrerStagesPrevus());
		assertEquals(Stage.EN_COURS, statut(id));

		// un stage annulé ne redémarre pas
		stageService.annulerStage(id);
		assertEquals(0, stageService.demarrerStagesPrevus());
		assertEquals(Stage.ANNULE, statut(id));
	}

	// changer les dates du stage : nombre de jours à partir d'aujourd'hui
	private void changerDates(Long id, int debut, int fin)
	{
		long jour = 24 * 3600 * 1000L;
		Stage s = stageService.getStage(id);
		s.setDateDebut(new Date(System.currentTimeMillis() + debut * jour));
		s.setDateFin(new Date(System.currentTimeMillis() + fin * jour));
		stageService.modifierStage(s);
	}

	@Test
	void finAutomatique_apresLaDateDeFin()
	{
		Long id = creerStage(etudiant, Stage.EN_COURS);
		Long idEtape = declarerEtape(id);

		// date de fin passée mais étape non validée : le stage reste en cours, en retard
		changerDates(id, -30, -1);
		assertEquals(0, stageService.terminerStagesPrevus());
		assertTrue(stageService.getStage(id).estEnRetard());

		// étape validée, mais le dernier jour du stage n'est pas passé
		etapeStageService.validerEtape(idEtape);
		changerDates(id, -30, 0);
		assertFalse(stageService.getStage(id).estEnRetard());
		assertEquals(0, stageService.terminerStagesPrevus());
		assertEquals(Stage.EN_COURS, statut(id));

		changerDates(id, -30, -1);
		assertEquals(1, stageService.terminerStagesPrevus());
		assertEquals(Stage.TERMINE, statut(id));
	}

	@Test
	void prolonger_changeLaDateDeFin() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_COURS);
		etapeStageService.validerEtape(declarerEtape(id));
		changerDates(id, -30, -1);
		String url = "/api/stages/" + id + "/prolonger";
		String jeton = jeton("prof" + numero);
		String idEnseignant = encadrant.getId().toString();

		// date avant l'ancienne, date invalide, administrateur
		mockMvc.perform(put(url).param("idEnseignant", idEnseignant).param("dateFin", "2020-01-01")
				.header("Authorization", jeton)).andExpect(status().isConflict());
		mockMvc.perform(put(url).param("idEnseignant", idEnseignant).param("dateFin", "demain")
				.header("Authorization", jeton)).andExpect(status().isBadRequest());
		mockMvc.perform(put(url).param("idEnseignant", idEnseignant).param("dateFin", "2099-06-30")
				.header("Authorization", jeton("admin"))).andExpect(status().isForbidden());

		// stage prolongé : il ne se termine plus automatiquement
		mockMvc.perform(put(url).param("idEnseignant", idEnseignant).param("dateFin", "2099-06-30")
				.header("Authorization", jeton)).andExpect(status().isOk())
				.andExpect(jsonPath("$.dateFin").value(containsString("2099-06-30")));
		assertEquals(0, stageService.terminerStagesPrevus());
		assertEquals(Stage.EN_COURS, statut(id));

		// depuis la fiche de suivi
		MockHttpSession prof = connecter("prof" + numero);
		mockMvc.perform(post("/enseignant/prolongerStage").session(prof).param("id", id.toString()).param("dateFin", "2099-07-31"))
				.andExpect(redirectedUrl("suivi?id=" + etudiant.getId())).andExpect(flash().attributeExists("message"));
		mockMvc.perform(post("/enseignant/prolongerStage").session(prof).param("id", id.toString()))
				.andExpect(flash().attributeExists("erreurWorkflow"));
		// un stage terminé n'est plus prolongé
		stageService.terminerStage(id);
		mockMvc.perform(put(url).param("idEnseignant", idEnseignant).param("dateFin", "2099-12-31")
				.header("Authorization", jeton)).andExpect(status().isConflict());
	}

	@Test
	void passagesInterdits_refuses() throws Exception
	{
		Long enAttente = creerStage(null, Stage.EN_ATTENTE);
		Long enCours = creerStage(etudiant, Stage.EN_COURS);
		action("demarrer", enCours, "prof" + numero).andExpect(status().isConflict());
		action("annuler", enAttente, "admin").andExpect(status().isOk());
		action("annuler", enCours, "admin").andExpect(status().isOk());
		// un état final ne change plus
		action("annuler", enCours, "admin").andExpect(status().isConflict());
		action("annuler", creerStage(null, Stage.TERMINE), "admin").andExpect(status().isConflict());
		action("demarrer", enCours, "prof" + numero).andExpect(status().isConflict());
		action("terminer", enCours, "prof" + numero).andExpect(status().isConflict());
		assertEquals(Stage.ANNULE, statut(enCours));
		action("demarrer", 999999L, "prof" + numero).andExpect(status().isNotFound());
	}

	@Test
	void chaqueActionEstReserveeASonRole() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_COURS);
		action("demarrer", id, "admin").andExpect(status().isForbidden());
		action("terminer", id, "admin").andExpect(status().isForbidden());
		action("annuler", id, "prof" + numero).andExpect(status().isForbidden());
		action("terminer", id, "etu" + numero).andExpect(status().isForbidden());
		// un enseignant qui n'encadre pas l'étudiant
		Enseignant autre = enseignantService.ajouterEnseignant(
				new Enseignant("Autre", "Test", "autre" + numero + "@iit.tn", "20000000", "Assistant", "Informatique"));
		for (String action : new String[] { "demarrer", "terminer" })
		{
			mockMvc.perform(put("/api/stages/" + id + "/" + action).param("idEnseignant", autre.getId().toString())
					.header("Authorization", jeton("autre" + numero))).andExpect(status().isForbidden());
			mockMvc.perform(post("/enseignant/" + action + "Stage").session(connecter("autre" + numero)).param("id", id.toString()))
					.andExpect(redirectedUrl("etudiants"));
		}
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
	void etapeValidee_nEstPlusModifiee() throws Exception
	{
		Long idEtape = declarerEtape(creerStage(etudiant, Stage.EN_COURS));
		String url = "/api/etudiants/" + etudiant.getId() + "/etapes/" + idEtape;
		mockMvc.perform(put(url).header("Authorization", jeton("etu" + numero))
				.contentType(MediaType.APPLICATION_JSON).content("{\"libelle\":\"Conception\",\"avancement\":80}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.avancement").value(80));
		etapeStageService.validerEtape(idEtape);
		mockMvc.perform(put(url).header("Authorization", jeton("etu" + numero))
				.contentType(MediaType.APPLICATION_JSON).content("{\"libelle\":\"Conception\",\"avancement\":10}"))
				.andExpect(status().isConflict());
		assertEquals(80, etapeStageService.getEtape(idEtape).getAvancement());
	}

	@Test
	void ficheDeSuivi_afficheLesLivrables() throws Exception
	{
		creerStage(etudiant, Stage.EN_COURS);
		String fiche = "/enseignant/suivi?id=" + etudiant.getId();
		MockHttpSession prof = connecter("prof" + numero);
		mockMvc.perform(get(fiche).session(prof)).andExpect(content().string(containsString("aucun livrable")));
		mockMvc.perform(post("/api/etudiants/" + etudiant.getId() + "/livrables").header("Authorization", jeton("etu" + numero))
				.contentType(MediaType.APPLICATION_JSON).content("{\"titre\":\"Rapport\",\"lien\":\"https://example.org/rapport.pdf\"}"))
				.andExpect(status().isCreated());
		mockMvc.perform(get(fiche).session(prof)).andExpect(content().string(containsString("https://example.org/rapport.pdf")));
	}

	@Test
	void boutonsSsr_selonLEtat() throws Exception
	{
		Long id = creerStage(etudiant, Stage.EN_ATTENTE);
		MockHttpSession admin = connecter("admin");
		mockMvc.perform(get("/admin/stage/edit").param("id", id.toString()).session(admin))
				.andExpect(content().string(containsString("démarre automatiquement")))
				.andExpect(content().string(containsString("Annuler le stage")));

		// l'encadrant démarre puis termine depuis la fiche de suivi
		MockHttpSession prof = connecter("prof" + numero);
		String fiche = "suivi?id=" + etudiant.getId();
		mockMvc.perform(get("/enseignant/" + fiche).session(prof))
				.andExpect(content().string(containsString("Démarrer le stage")))
				.andExpect(content().string(not(containsString("Terminer le stage"))));
		mockMvc.perform(post("/enseignant/demarrerStage").param("id", id.toString()).session(prof))
				.andExpect(redirectedUrl(fiche)).andExpect(flash().attributeExists("message"));
		mockMvc.perform(post("/enseignant/demarrerStage").param("id", id.toString()).session(prof))
				.andExpect(flash().attributeExists("erreurWorkflow"));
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
