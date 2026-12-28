package spring.stages;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.security.JwtUtil;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;
import spring.stages.service.IStageService;

// un test par bug corrigé ; sans @Transactional pour que chaque requête enregistre vraiment dans la base
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:corrections;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CorrectionsTest
{
	private static final String INEXISTANT = "999999";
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
	private IEntrepriseService entrepriseService;

	@Autowired
	private IStageService stageService;

	private MockHttpSession admin;
	private String jeton; // pour l'API REST
	private Entreprise entreprise;

	@BeforeEach
	void preparer() throws Exception
	{
		if (!personneService.loginExiste("admin"))
			personneService.ajouterAdmin();
		admin = (MockHttpSession) mockMvc.perform(post("/login").param("username", "admin").param("password", "admin"))
				.andReturn().getRequest().getSession();
		mockMvc.perform(get("/accueil").session(admin));
		jeton = "Bearer " + jwtUtil.genererJeton(personneService.getPersonne("admin"));
		entreprise = new Entreprise();
		entreprise.setNom("Entreprise Test");
		entreprise = entrepriseService.ajouterEntreprise(entreprise);
	}

	private Etudiant creerEtudiant(String nom)
	{
		numero++;
		return etudiantService.ajouterEtudiant(
				new Etudiant(nom, "Test", "etu" + numero + "@iit.tn", "50000000", "MAT" + numero, "GLID3"));
	}

	private Stage creerStage(Etudiant etudiant)
	{
		Stage stage = new Stage();
		stage.setSujet("Stage de test");
		stage.setDateDebut(new Date());
		stage.setDateFin(new Date());
		stage.setStatut(Stage.EN_COURS);
		stage.setEtudiant(etudiant);
		stage.setEntreprise(entreprise);
		return stageService.ajouterStage(stage);
	}

	private MockHttpServletRequestBuilder formulaireStage(String action, Etudiant etudiant, String debut, String fin)
	{
		return post("/admin/stage/" + action).session(admin).param("sujet", "Sujet modifié").param("statut", "EN_COURS")
				.param("etudiant", etudiant.getId().toString()).param("entreprise", entreprise.getId().toString())
				.param("dateDebut", debut).param("dateFin", fin);
	}

	private String jsonStage(Etudiant etudiant, String debut, String fin)
	{
		return "{\"sujet\":\"Sujet REST\",\"dateDebut\":\"" + debut + "\",\"dateFin\":\"" + fin + "\",\"etudiantId\":"
				+ etudiant.getId() + ",\"entrepriseId\":" + entreprise.getId() + "}";
	}

	// bug 1
	@Test
	void texteTropLong_messageDansLeFormulaire() throws Exception
	{
		String texte = "x".repeat(101);
		for (String champ : new String[] { "email", "telephone", "niveau" })
		{
			mockMvc.perform(post("/admin/etudiant/save").session(admin).param("nom", "Nom").param("prenom", "Prenom")
					.param("matricule", "LONG1").param("username", "long1").param("password", "secret1").param(champ, texte))
					.andExpect(view().name("formEtudiant"))
					.andExpect(model().attributeHasFieldErrors("etudiant", champ))
					.andExpect(content().string(containsString("caractères au maximum")));
			mockMvc.perform(post("/inscription").param("nom", "Nom").param("prenom", "Prenom")
					.param("matricule", "LONG1").param("username", "long1").param("password", "secret1").param(champ, texte))
					.andExpect(view().name("formInscription"))
					.andExpect(model().attributeHasFieldErrors("etudiant", champ));
		}
		for (String champ : new String[] { "email", "telephone", "grade", "departement" })
			mockMvc.perform(post("/admin/enseignant/save").session(admin).param("nom", "Nom").param("prenom", "Prenom")
					.param("username", "long2").param("password", "secret1").param(champ, texte))
					.andExpect(view().name("formEnseignant"))
					.andExpect(model().attributeHasFieldErrors("enseignant", champ));
		for (String champ : new String[] { "email", "telephone", "secteur", "adresse" })
			mockMvc.perform(post("/admin/entreprise/save").session(admin).param("nom", "Nom").param(champ, texte))
					.andExpect(view().name("formEntreprise"))
					.andExpect(model().attributeHasFieldErrors("entreprise", champ));
	}

	// bug 2
	@Test
	void etudiantAyantDejaUnStage_refuse() throws Exception
	{
		Etudiant pris = creerEtudiant("Pris");
		Stage premier = creerStage(pris);
		Stage second = creerStage(creerEtudiant("Autre"));
		mockMvc.perform(formulaireStage("save", pris, "2026-02-01", "2026-05-31"))
				.andExpect(view().name("formStage"))
				.andExpect(model().attributeHasFieldErrors("stage", "etudiant"));
		mockMvc.perform(formulaireStage("update", pris, "2026-02-01", "2026-05-31").param("id", second.getId().toString()))
				.andExpect(view().name("editStage"))
				.andExpect(model().attributeHasFieldErrors("stage", "etudiant"));
		mockMvc.perform(put("/api/stages/" + second.getId()).header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON)
				.content(jsonStage(pris, "2026-02-01", "2026-05-31"))).andExpect(status().isConflict());
		// modifier un stage en gardant son étudiant reste possible
		mockMvc.perform(formulaireStage("update", pris, "2026-02-01", "2026-05-31").param("id", premier.getId().toString()))
				.andExpect(view().name("confirmationStage"));
		mockMvc.perform(put("/api/stages/" + premier.getId()).header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON)
				.content(jsonStage(pris, "2026-02-01", "2026-05-31"))).andExpect(status().isOk());
	}

	// bug 3
	@Test
	void elementSupprimeEntreTemps_retourALaListe() throws Exception
	{
		String retour = "index?erreur=introuvable";
		mockMvc.perform(post("/admin/etudiant/update").session(admin).param("id", INEXISTANT).param("nom", "Nom")
				.param("prenom", "Prenom").param("matricule", "ABS1")).andExpect(redirectedUrl(retour));
		mockMvc.perform(post("/admin/etudiant/affecter").session(admin).param("id", INEXISTANT).param("encadrant", ""))
				.andExpect(redirectedUrl(retour));
		mockMvc.perform(post("/admin/enseignant/update").session(admin).param("id", INEXISTANT).param("nom", "Nom")
				.param("prenom", "Prenom")).andExpect(redirectedUrl(retour));
		mockMvc.perform(post("/admin/entreprise/update").session(admin).param("id", INEXISTANT).param("nom", "Nom"))
				.andExpect(redirectedUrl(retour));
		mockMvc.perform(formulaireStage("update", creerEtudiant("Libre"), "2026-02-01", "2026-05-31").param("id", INEXISTANT))
				.andExpect(redirectedUrl(retour));
		for (String liste : new String[] { "etudiant", "enseignant", "entreprise", "stage" })
			mockMvc.perform(get("/admin/" + liste + "/" + retour).session(admin)).andExpect(status().isOk())
					.andExpect(content().string(containsString("Enregistrement impossible")));
		// l'ancien message de suppression refusée est conservé
		mockMvc.perform(get("/admin/stage/index?erreur=suivi").session(admin))
				.andExpect(content().string(containsString("Impossible de supprimer ce stage")));
	}

	// bug 4
	@Test
	void parametresDePaginationInvalides_api400() throws Exception
	{
		for (String ressource : new String[] { "etudiants", "enseignants", "entreprises", "stages" })
			for (String parametres : new String[] { "page=-1", "taille=0" })
				mockMvc.perform(get("/api/" + ressource + "?motCle=a&" + parametres).header("Authorization", jeton))
						.andExpect(status().isBadRequest())
						.andExpect(content().string(containsString("Paramètre invalide")));
	}

	// bug 5
	@Test
	void matriculeDejaUtilise_refuse() throws Exception
	{
		Etudiant premier = creerEtudiant("Premier");
		Etudiant second = creerEtudiant("Second");
		mockMvc.perform(post("/admin/etudiant/save").session(admin).param("nom", "Nom").param("prenom", "Prenom")
				.param("matricule", premier.getMatricule()).param("username", "doublon").param("password", "secret1"))
				.andExpect(view().name("formEtudiant"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "matricule"));
		mockMvc.perform(post("/admin/etudiant/update").session(admin).param("id", second.getId().toString())
				.param("nom", "Nom").param("prenom", "Prenom").param("matricule", premier.getMatricule()))
				.andExpect(view().name("editEtudiant"))
				.andExpect(model().attributeHasFieldErrors("etudiant", "matricule"));
		String json = "{\"nom\":\"Nom\",\"prenom\":\"Prenom\",\"matricule\":\"" + premier.getMatricule() + "\"}";
		mockMvc.perform(post("/api/etudiants").header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isConflict());
		mockMvc.perform(put("/api/etudiants/" + second.getId()).header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON)
				.content(json)).andExpect(status().isConflict());
		// garder son propre matricule reste possible
		mockMvc.perform(post("/admin/etudiant/update").session(admin).param("id", second.getId().toString())
				.param("nom", "Nouveau").param("prenom", "Prenom").param("matricule", second.getMatricule()))
				.andExpect(view().name("confirmationEtudiant"));
	}

	// bug 6
	@Test
	void dateFinAvantDateDebut_refusee() throws Exception
	{
		Etudiant etudiant = creerEtudiant("Dates");
		mockMvc.perform(formulaireStage("save", etudiant, "2026-05-31", "2026-02-01"))
				.andExpect(view().name("formStage"))
				.andExpect(model().attributeHasFieldErrors("stage", "dateFin"));
		mockMvc.perform(post("/api/stages").header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON)
				.content(jsonStage(etudiant, "2026-05-31", "2026-02-01"))).andExpect(status().isBadRequest());
		Stage stage = creerStage(etudiant);
		mockMvc.perform(formulaireStage("update", etudiant, "2026-05-31", "2026-02-01").param("id", stage.getId().toString()))
				.andExpect(view().name("editStage"))
				.andExpect(model().attributeHasFieldErrors("stage", "dateFin"));
		mockMvc.perform(put("/api/stages/" + stage.getId()).header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON)
				.content(jsonStage(etudiant, "2026-05-31", "2026-02-01"))).andExpect(status().isBadRequest());
	}

	// bug 7
	@Test
	void suppressionDuDernierDeLaPage_dernierePageAffichee() throws Exception
	{
		Etudiant dernier = null;
		for (int i = 0; i < 7; i++)
			dernier = creerEtudiant("Paginee");
		String url = mockMvc.perform(get("/admin/etudiant/delete").session(admin).param("id", dernier.getId().toString())
				.param("page", "2").param("motCle", "Paginee")).andReturn().getResponse().getRedirectedUrl();
		assertEquals("index?page=2&motCle=Paginee", url);
		mockMvc.perform(get("/admin/etudiant/" + url).session(admin))
				.andExpect(model().attribute("pageCourante", 1))
				.andExpect(content().string(containsString("Paginee")));
		// les autres listes ont le même comportement
		for (int i = 0; i < 7; i++)
			creerStage(null);
		for (String liste : new String[] { "entreprise", "stage" })
			mockMvc.perform(get("/admin/" + liste + "/index?page=99").session(admin)).andExpect(status().isOk())
					.andExpect(content().string(not(containsString("ne correspond"))));
	}
}
