package spring.stages.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static spring.stages.web.UtilisateurTest.utilisateur;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(SuiviEnseignantRestController.class)
class SuiviEnseignantRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEnseignantService enseignantService;

	@MockitoBean
	private IEtudiantService etudiantService;

	@MockitoBean
	private IStageService stageService;

	@MockitoBean
	private IReunionService reunionService;

	@MockitoBean
	private IObservationService observationService;

	@MockitoBean
	private IEtapeStageService etapeStageService;

	@MockitoBean
	private ILivrableService livrableService;

	private Enseignant creerEnseignant(Long id, String nom)
	{
		Enseignant e = new Enseignant();
		e.setId(id);
		e.setNom(nom);
		e.setPrenom("Sami");
		return e;
	}

	private Etudiant creerEtudiant(Long id, String nom, Enseignant encadrant)
	{
		Etudiant et = new Etudiant();
		et.setId(id);
		et.setNom(nom);
		et.setPrenom("Youssef");
		et.setMatricule("ETU00" + id);
		et.setEncadrant(encadrant);
		return et;
	}

	private Stage creerStage(Long id, Etudiant etudiant)
	{
		Entreprise ent = new Entreprise();
		ent.setId(1L);
		ent.setNom("Vermeg");

		Stage s = new Stage();
		s.setId(id);
		s.setSujet("API REST Spring Boot");
		s.setDateDebut(new Date());
		s.setDateFin(new Date());
		s.setStatut(Stage.EN_COURS);
		s.setEtudiant(etudiant);
		s.setEntreprise(ent);
		return s;
	}

	@Test
	void ajouterReunion_sansStage_retourne400() throws Exception
	{
		when(enseignantService.getEnseignant(2L)).thenReturn(creerEnseignant(2L, "Trabelsi"));

		String body = """
				{
					"dateReunion": "2026-03-15",
					"sujet": "Point d'avancement"
				}
				""";

		mockMvc.perform(post("/api/reunions").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isBadRequest());

		verify(reunionService, never()).ajouterReunion(any(Reunion.class));
	}

	@Test
	void consulterStageEtudiant_autreEnseignant_retourne403() throws Exception
	{
		Enseignant prof1 = creerEnseignant(1L, "Prof1");
		Enseignant prof2 = creerEnseignant(2L, "Prof2");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof1);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof2);
		when(etudiantService.getEtudiant(1L)).thenReturn(et);

		mockMvc.perform(get("/api/enseignants/2/etudiants/1/stage").principal(utilisateur("ENSEIGNANT", 2L)))
				.andExpect(status().isForbidden());
	}

	@Test
	void ajouterReunion_valide_retourne201() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Trabelsi");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof);
		Stage stage = creerStage(10L, et);

		Reunion creee = new Reunion();
		creee.setId(5L);
		creee.setDateReunion(new Date());
		creee.setSujet("Point d'avancement");
		creee.setCompteRendu("RAS");
		creee.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(stageService.getStage(10L)).thenReturn(stage);
		when(reunionService.ajouterReunion(any(Reunion.class))).thenReturn(creee);

		String body = """
				{
					"dateReunion": "2026-03-15",
					"sujet": "Point d'avancement",
					"compteRendu": "RAS",
					"stageId": 10
				}
				""";

		mockMvc.perform(post("/api/reunions").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(5))
				.andExpect(jsonPath("$.stageId").value(10));
	}

	@Test
	void ajouterReunion_autreEnseignant_retourne403() throws Exception
	{
		Enseignant prof1 = creerEnseignant(1L, "Prof1");
		Enseignant prof2 = creerEnseignant(2L, "Prof2");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof1);
		Stage stage = creerStage(10L, et);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof2);
		when(stageService.getStage(10L)).thenReturn(stage);

		String body = """
				{
					"dateReunion": "2026-03-15",
					"sujet": "Point d'avancement",
					"stageId": 10
				}
				""";

		mockMvc.perform(post("/api/reunions").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isForbidden());

		verify(reunionService, never()).ajouterReunion(any(Reunion.class));
	}

	@Test
	void modifierReunion_valide_retourne200() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Trabelsi");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof);
		Stage stage = creerStage(10L, et);

		Reunion existante = new Reunion();
		existante.setId(5L);
		existante.setDateReunion(new Date());
		existante.setSujet("Ancien sujet");
		existante.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(reunionService.getReunion(5L)).thenReturn(existante);
		when(reunionService.modifierReunion(any(Reunion.class))).thenReturn(existante);

		String body = """
				{
					"dateReunion": "2026-03-20",
					"sujet": "Nouveau sujet",
					"compteRendu": "Compte rendu mis à jour"
				}
				""";

		mockMvc.perform(put("/api/reunions/5").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sujet").value("Nouveau sujet"));
	}

	@Test
	void supprimerReunion_valide_retourne204() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Trabelsi");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof);
		Stage stage = creerStage(10L, et);

		Reunion existante = new Reunion();
		existante.setId(5L);
		existante.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(reunionService.getReunion(5L)).thenReturn(existante);

		mockMvc.perform(delete("/api/reunions/5").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2"))
				.andExpect(status().isNoContent());

		verify(reunionService).supprimerReunion(5L);
	}

	@Test
	void ajouterObservation_valide_retourne201() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Trabelsi");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof);
		Stage stage = creerStage(10L, et);

		Observation obs = new Observation();
		obs.setId(7L);
		obs.setDateObservation(new Date());
		obs.setContenu("Bon travail sur les services");
		obs.setRecommandation("Ajouter les tests unitaires");
		obs.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(stageService.getStage(10L)).thenReturn(stage);
		when(observationService.ajouterObservation(any(Observation.class))).thenReturn(obs);

		String body = """
				{
					"contenu": "Bon travail sur les services",
					"recommandation": "Ajouter les tests unitaires",
					"stageId": 10
				}
				""";

		mockMvc.perform(post("/api/observations").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(7))
				.andExpect(jsonPath("$.recommandation").value("Ajouter les tests unitaires"));
	}

	@Test
	void validerEtape_valide_retourne200() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Trabelsi");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof);
		Stage stage = creerStage(10L, et);

		EtapeStage etape = new EtapeStage();
		etape.setId(3L);
		etape.setLibelle("Conception UML");
		etape.setAvancement(100);
		etape.setValidee(false);
		etape.setStage(stage);

		EtapeStage etapeValidee = new EtapeStage();
		etapeValidee.setId(3L);
		etapeValidee.setLibelle("Conception UML");
		etapeValidee.setAvancement(100);
		etapeValidee.setValidee(true);
		etapeValidee.setDateValidation(new Date());
		etapeValidee.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(etapeStageService.getEtape(3L)).thenReturn(etape);
		when(etapeStageService.validerEtape(3L)).thenReturn(etapeValidee);

		mockMvc.perform(put("/api/etapes/3/validation").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.validee").value(true));
	}

	@Test
	void validerEtape_autreEnseignant_retourne403() throws Exception
	{
		Enseignant prof1 = creerEnseignant(1L, "Prof1");
		Enseignant prof2 = creerEnseignant(2L, "Prof2");
		Etudiant et = creerEtudiant(1L, "Ben Ali", prof1);
		Stage stage = creerStage(10L, et);

		EtapeStage etape = new EtapeStage();
		etape.setId(3L);
		etape.setStage(stage);

		when(enseignantService.getEnseignant(2L)).thenReturn(prof2);
		when(etapeStageService.getEtape(3L)).thenReturn(etape);

		mockMvc.perform(put("/api/etapes/3/validation").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2"))
				.andExpect(status().isForbidden());

		verify(etapeStageService, never()).validerEtape(3L);
	}

	@Test
	void listerLivrables_encadrant_retourneListe() throws Exception
	{
		Enseignant prof = creerEnseignant(2L, "Prof");
		Stage stage = creerStage(10L, creerEtudiant(1L, "Ben Ali", prof));
		Livrable l = new Livrable();
		l.setId(5L);
		l.setTitre("Rapport final");
		l.setLien("https://example.org/rapport.pdf");
		l.setStage(stage);
		when(enseignantService.getEnseignant(2L)).thenReturn(prof);
		when(stageService.getStage(10L)).thenReturn(stage);
		when(livrableService.listerLivrablesParStage(10L)).thenReturn(List.of(l));

		mockMvc.perform(get("/api/livrables").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2").param("idStage", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titre").value("Rapport final"))
				.andExpect(jsonPath("$[0].lien").value("https://example.org/rapport.pdf"));
	}

	@Test
	void listerLivrables_autreEnseignant_retourne403() throws Exception
	{
		Stage stage = creerStage(10L, creerEtudiant(1L, "Ben Ali", creerEnseignant(1L, "Prof1")));
		when(enseignantService.getEnseignant(2L)).thenReturn(creerEnseignant(2L, "Prof2"));
		when(stageService.getStage(10L)).thenReturn(stage);

		mockMvc.perform(get("/api/livrables").principal(utilisateur("ENSEIGNANT", 2L)).param("idEnseignant", "2").param("idStage", "10"))
				.andExpect(status().isForbidden());
		verify(livrableService, never()).listerLivrablesParStage(10L);
	}
}
