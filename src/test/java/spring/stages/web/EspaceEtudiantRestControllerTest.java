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

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Stage;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IStageService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(EspaceEtudiantRestController.class)
class EspaceEtudiantRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEtudiantService etudiantService;

	@MockitoBean
	private IStageService stageService;

	@MockitoBean
	private IEtapeStageService etapeStageService;

	@MockitoBean
	private ILivrableService livrableService;

	@MockitoBean
	private IObservationService observationService;

	private Etudiant creerEtudiant(Long id, String nom)
	{
		Etudiant et = new Etudiant();
		et.setId(id);
		et.setNom(nom);
		et.setPrenom("Youssef");
		et.setMatricule("ETU00" + id);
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
	void consulterMonStage_existant_retourne200() throws Exception
	{
		Etudiant et = creerEtudiant(1L, "Ben Ali");
		Stage stage = creerStage(10L, et);
		when(etudiantService.getEtudiant(1L)).thenReturn(et);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage);

		mockMvc.perform(get("/api/etudiants/1/stage").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(10))
				.andExpect(jsonPath("$.sujet").value("API REST Spring Boot"));
	}

	@Test
	void consulterMonStage_introuvable_retourne404() throws Exception
	{
		when(etudiantService.getEtudiant(99L)).thenReturn(null);

		mockMvc.perform(get("/api/etudiants/99/stage").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 99L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Étudiant ou stage introuvable"))
				.andExpect(jsonPath("$.statut").value(404));
	}

	@Test
	void deposerLivrable_lienJavascript_retourne400() throws Exception
	{
		String json = """
				{
					"titre": "Rapport",
					"lien": "javascript:alert(1)"
				}
				""";

		mockMvc.perform(post("/api/etudiants/1/livrables").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erreurs.lien").value("Le lien doit commencer par http:// ou https://"));

		verify(livrableService, never()).deposerLivrable(any());
	}

	@Test
	void declarerAvancement_valide_retourne201() throws Exception
	{
		Etudiant et = creerEtudiant(1L, "Ben Ali");
		Stage stage = creerStage(10L, et);

		EtapeStage etape = new EtapeStage();
		etape.setId(3L);
		etape.setLibelle("Développement API");
		etape.setAvancement(50);
		etape.setDateDeclaration(new Date());
		etape.setValidee(false);
		etape.setStage(stage);

		when(etudiantService.getEtudiant(1L)).thenReturn(et);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage);
		when(etapeStageService.declarerAvancement(any(EtapeStage.class))).thenReturn(etape);

		String body = """
				{
					"libelle": "Développement API",
					"description": "Contrôleurs REST en cours",
					"avancement": 50
				}
				""";

		mockMvc.perform(post("/api/etudiants/1/etapes").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(3))
				.andExpect(jsonPath("$.avancement").value(50))
				.andExpect(jsonPath("$.validee").value(false));
	}

	@Test
	void declarerAvancement_invalide_retourne400() throws Exception
	{
		String body = """
				{
					"libelle": "A",
					"avancement": 150
				}
				""";

		mockMvc.perform(post("/api/etudiants/1/etapes").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isBadRequest());
	}

	@Test
	void modifierAvancement_autreEtudiant_retourne403() throws Exception
	{
		Etudiant et1 = creerEtudiant(1L, "Etudiant1");
		Etudiant et2 = creerEtudiant(2L, "Etudiant2");
		Stage stage1 = creerStage(10L, et1);
		Stage stage2 = creerStage(20L, et2);

		EtapeStage etapeAutre = new EtapeStage();
		etapeAutre.setId(9L);
		etapeAutre.setStage(stage2);

		when(etudiantService.getEtudiant(1L)).thenReturn(et1);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage1);
		when(etapeStageService.getEtape(9L)).thenReturn(etapeAutre);

		String body = """
				{
					"libelle": "Tentative modification",
					"avancement": 80
				}
				""";

		mockMvc.perform(put("/api/etudiants/1/etapes/9").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isForbidden());

		verify(etapeStageService, never()).declarerAvancement(any(EtapeStage.class));
	}

	@Test
	void deposerLivrable_valide_retourne201() throws Exception
	{
		Etudiant et = creerEtudiant(1L, "Ben Ali");
		Stage stage = creerStage(10L, et);

		Livrable livrable = new Livrable();
		livrable.setId(4L);
		livrable.setTitre("Rapport intermédiaire");
		livrable.setLien("https://github.com/exemple/rapport");
		livrable.setDateDepot(new Date());
		livrable.setStage(stage);

		when(etudiantService.getEtudiant(1L)).thenReturn(et);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage);
		when(livrableService.deposerLivrable(any(Livrable.class))).thenReturn(livrable);

		String body = """
				{
					"titre": "Rapport intermédiaire",
					"lien": "https://github.com/exemple/rapport",
					"description": "Version 1"
				}
				""";

		mockMvc.perform(post("/api/etudiants/1/livrables").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(4))
				.andExpect(jsonPath("$.titre").value("Rapport intermédiaire"));
	}

	@Test
	void supprimerLivrable_autreEtudiant_retourne403() throws Exception
	{
		Etudiant et1 = creerEtudiant(1L, "Etudiant1");
		Etudiant et2 = creerEtudiant(2L, "Etudiant2");
		Stage stage1 = creerStage(10L, et1);
		Stage stage2 = creerStage(20L, et2);

		Livrable livrableAutre = new Livrable();
		livrableAutre.setId(8L);
		livrableAutre.setStage(stage2);

		when(etudiantService.getEtudiant(1L)).thenReturn(et1);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage1);
		when(livrableService.getLivrable(8L)).thenReturn(livrableAutre);

		mockMvc.perform(delete("/api/etudiants/1/livrables/8").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L))
				.andExpect(status().isForbidden());

		verify(livrableService, never()).supprimerLivrable(8L);
	}

	@Test
	void lireMesObservations_retourneListe() throws Exception
	{
		Etudiant et = creerEtudiant(1L, "Ben Ali");
		Stage stage = creerStage(10L, et);

		Observation obs = new Observation();
		obs.setId(1L);
		obs.setDateObservation(new Date());
		obs.setContenu("Très bon avancement");
		obs.setRecommandation("Continuer ainsi");
		obs.setStage(stage);

		when(etudiantService.getEtudiant(1L)).thenReturn(et);
		when(stageService.getStageParEtudiant(1L)).thenReturn(stage);
		when(observationService.listerObservationsParStage(10L)).thenReturn(List.of(obs));

		mockMvc.perform(get("/api/etudiants/1/observations").sessionAttr("profil", "ETUDIANT").sessionAttr("idUtilisateur", 1L))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].contenu").value("Très bon avancement"))
				.andExpect(jsonPath("$[0].recommandation").value("Continuer ainsi"));
	}
}
