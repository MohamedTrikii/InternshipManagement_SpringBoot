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
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(StageRestController.class)
class StageRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IStageService stageService;

	@MockitoBean
	private IEtudiantService etudiantService;

	@MockitoBean
	private IEntrepriseService entrepriseService;

	private Stage creerStage(Long id, String sujet)
	{
		Etudiant etu = new Etudiant();
		etu.setId(1L);
		etu.setNom("Ben Ali");
		etu.setPrenom("Sami");

		Entreprise ent = new Entreprise();
		ent.setId(2L);
		ent.setNom("Sofrecom");

		Stage s = new Stage();
		s.setId(id);
		s.setSujet(sujet);
		s.setDescription("Développement d'une API REST");
		s.setDateDebut(new Date());
		s.setDateFin(new Date());
		s.setStatut(Stage.EN_COURS);
		s.setEtudiant(etu);
		s.setEntreprise(ent);
		return s;
	}

	@Test
	void listerStagesRetourne200() throws Exception
	{
		Stage s = creerStage(1L, "API REST Spring Boot");
		when(stageService.listerStages()).thenReturn(List.of(s));

		mockMvc.perform(get("/api/stages"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].sujet").value("API REST Spring Boot"))
			.andExpect(jsonPath("$[0].etudiantId").value(1))
			.andExpect(jsonPath("$[0].entrepriseId").value(2));
	}

	@Test
	void chercherStagesAvecFiltreRetourne200() throws Exception
	{
		Stage s = creerStage(1L, "API REST Spring Boot");
		when(stageService.chercherStages("API", "EN_COURS", 0, 20))
			.thenReturn(new PageImpl<Stage>(List.of(s)));

		mockMvc.perform(get("/api/stages").param("motCle", "API").param("statut", "EN_COURS"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].statut").value("EN_COURS"));
	}

	@Test
	void getStageExistantRetourne200() throws Exception
	{
		Stage s = creerStage(1L, "API REST Spring Boot");
		when(stageService.getStage(1L)).thenReturn(s);

		mockMvc.perform(get("/api/stages/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.entrepriseNom").value("Sofrecom"));
	}

	@Test
	void getStageInexistantRetourne404() throws Exception
	{
		when(stageService.getStage(99L)).thenReturn(null);

		mockMvc.perform(get("/api/stages/99"))
			.andExpect(status().isNotFound());
	}

	@Test
	void getStageParEtudiantRetourne200() throws Exception
	{
		Stage s = creerStage(1L, "API REST Spring Boot");
		when(stageService.getStageParEtudiant(1L)).thenReturn(s);

		mockMvc.perform(get("/api/stages/etudiant/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.etudiantId").value(1));
	}

	@Test
	void creerStageValideRetourne201() throws Exception
	{
		Stage cree = creerStage(10L, "Portail RH");
		when(etudiantService.getEtudiant(1L)).thenReturn(cree.getEtudiant());
		when(entrepriseService.getEntreprise(2L)).thenReturn(cree.getEntreprise());
		when(stageService.getStageParEtudiant(1L)).thenReturn(null);
		when(stageService.ajouterStage(any(Stage.class))).thenReturn(cree);

		String json = "{\"sujet\":\"Portail RH\",\"description\":\"Stage PFE\",\"dateDebut\":\"2026-02-01\",\"dateFin\":\"2026-06-30\",\"etudiantId\":1,\"entrepriseId\":2}";

		mockMvc.perform(post("/api/stages")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(10))
			.andExpect(jsonPath("$.sujet").value("Portail RH"));
	}

	@Test
	void creerStageInvalideRetourne400() throws Exception
	{
		String jsonInvalide = "{\"sujet\":\"AB\"}";

		mockMvc.perform(post("/api/stages")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonInvalide))
			.andExpect(status().isBadRequest());

		verify(stageService, never()).ajouterStage(any());
	}

	@Test
	void creerStageEtudiantDejaAffecteRetourne409() throws Exception
	{
		Stage existant = creerStage(1L, "Stage existant");
		when(etudiantService.getEtudiant(1L)).thenReturn(existant.getEtudiant());
		when(entrepriseService.getEntreprise(2L)).thenReturn(existant.getEntreprise());
		when(stageService.getStageParEtudiant(1L)).thenReturn(existant);

		String json = "{\"sujet\":\"Portail RH\",\"dateDebut\":\"2026-02-01\",\"dateFin\":\"2026-06-30\",\"etudiantId\":1,\"entrepriseId\":2}";

		mockMvc.perform(post("/api/stages")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isConflict());

		verify(stageService, never()).ajouterStage(any());
	}

	@Test
	void modifierStageExistantRetourne200() throws Exception
	{
		Stage existant = creerStage(1L, "API REST Spring Boot");
		when(stageService.getStage(1L)).thenReturn(existant);
		when(etudiantService.getEtudiant(1L)).thenReturn(existant.getEtudiant());
		when(entrepriseService.getEntreprise(2L)).thenReturn(existant.getEntreprise());
		when(stageService.modifierStage(any(Stage.class))).thenReturn(existant);

		String json = "{\"sujet\":\"API REST v2\",\"dateDebut\":\"2026-02-01\",\"dateFin\":\"2026-06-30\",\"statut\":\"TERMINE\",\"etudiantId\":1,\"entrepriseId\":2}";

		mockMvc.perform(put("/api/stages/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.sujet").value("API REST v2"));
	}

	@Test
	void supprimerStageSansSuiviRetourne204() throws Exception
	{
		Stage existant = creerStage(1L, "API REST Spring Boot");
		when(stageService.getStage(1L)).thenReturn(existant);

		mockMvc.perform(delete("/api/stages/1"))
			.andExpect(status().isNoContent());

		verify(stageService).supprimerStage(1L);
	}

	@Test
	void supprimerStageAvecSuiviRetourne409() throws Exception
	{
		Stage existant = creerStage(1L, "API REST Spring Boot");
		existant.getReunions().add(new Reunion());
		when(stageService.getStage(1L)).thenReturn(existant);

		mockMvc.perform(delete("/api/stages/1"))
			.andExpect(status().isConflict());

		verify(stageService, never()).supprimerStage(any());
	}
}
