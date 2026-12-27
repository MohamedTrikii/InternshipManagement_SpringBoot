package spring.stages.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import spring.stages.service.IStageService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(StatistiquesRestController.class)
class StatistiquesRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IStageService stageService;

	@Test
	void getStatistiquesRetourne200() throws Exception
	{
		Map<String, Long> parStatut = new LinkedHashMap<String, Long>();
		parStatut.put("EN_COURS", 4L);
		parStatut.put("TERMINE", 2L);

		Map<String, Long> parEntreprise = new LinkedHashMap<String, Long>();
		parEntreprise.put("Sofrecom", 3L);

		when(stageService.compterStagesParStatut()).thenReturn(parStatut);
		when(stageService.compterStagesParEntreprise()).thenReturn(parEntreprise);
		when(stageService.compterEtudiantsSansEncadrant()).thenReturn(1L);

		mockMvc.perform(get("/api/statistiques"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.stagesParStatut.EN_COURS").value(4))
			.andExpect(jsonPath("$.stagesParStatut.TERMINE").value(2))
			.andExpect(jsonPath("$.stagesParEntreprise.Sofrecom").value(3))
			.andExpect(jsonPath("$.etudiantsSansEncadrant").value(1));
	}
}
