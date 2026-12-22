package spring.stages.web;

import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import spring.stages.service.IEnseignantService;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

@WebMvcTest(controllers = {
		EtudiantRestController.class,
		EnseignantRestController.class,
		EntrepriseRestController.class,
		StageRestController.class,
		StatistiquesRestController.class,
		SuiviEnseignantRestController.class,
		EspaceEtudiantRestController.class,
		OpenApiConfig.class
})
@ImportAutoConfiguration(classes = {
		org.springdoc.core.configuration.SpringDocConfiguration.class,
		org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration.class,
		org.springdoc.core.properties.SpringDocConfigProperties.class
})
class OpenApiDocumentationTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEtudiantService etudiantService;

	@MockitoBean
	private IEnseignantService enseignantService;

	@MockitoBean
	private IEntrepriseService entrepriseService;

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

	@Test
	void apiDocs_contientTousLesEndpointsDesTaches20_21_28_30() throws Exception
	{
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("API Gestion des Stages"))
				// Tâche #20
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiants")))
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiants/{id}/encadrant")))
				.andExpect(jsonPath("$.paths", hasKey("/api/enseignants")))
				// Tâche #21
				.andExpect(jsonPath("$.paths", hasKey("/api/entreprises")))
				.andExpect(jsonPath("$.paths", hasKey("/api/stages")))
				.andExpect(jsonPath("$.paths", hasKey("/api/statistiques")))
				// Tâche #28
				.andExpect(jsonPath("$.paths", hasKey("/api/enseignant/{idEnseignant}/etudiants")))
				.andExpect(jsonPath("$.paths", hasKey("/api/enseignant/{idEnseignant}/stages/{idStage}/reunions")))
				.andExpect(jsonPath("$.paths", hasKey("/api/enseignant/{idEnseignant}/stages/{idStage}/observations")))
				.andExpect(jsonPath("$.paths", hasKey("/api/enseignant/{idEnseignant}/etapes/{idEtape}/valider")))
				// Tâche #30
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiant/{idEtudiant}/stage")))
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiant/{idEtudiant}/etapes")))
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiant/{idEtudiant}/livrables")))
				.andExpect(jsonPath("$.paths", hasKey("/api/etudiant/{idEtudiant}/observations")));
	}
}
