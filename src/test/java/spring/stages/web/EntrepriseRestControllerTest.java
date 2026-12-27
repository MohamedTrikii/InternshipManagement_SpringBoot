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
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(EntrepriseRestController.class)
class EntrepriseRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEntrepriseService entrepriseService;

	private Entreprise creerEntreprise(Long id, String nom, String secteur)
	{
		Entreprise e = new Entreprise();
		e.setId(id);
		e.setNom(nom);
		e.setAdresse("Tunis");
		e.setSecteur(secteur);
		e.setEmail("contact@" + nom.toLowerCase().replace(" ", "") + ".tn");
		e.setTelephone("71000000");
		return e;
	}

	@Test
	void listerEntreprisesRetourne200() throws Exception
	{
		Entreprise e1 = creerEntreprise(1L, "Sofrecom", "Informatique");
		when(entrepriseService.listerEntreprises()).thenReturn(List.of(e1));

		mockMvc.perform(get("/api/entreprises"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].nom").value("Sofrecom"))
			.andExpect(jsonPath("$[0].secteur").value("Informatique"));
	}

	@Test
	void chercherEntreprisesAvecMotCleRetourne200() throws Exception
	{
		Entreprise e1 = creerEntreprise(1L, "Sofrecom", "Informatique");
		when(entrepriseService.chercherEntreprises("Sof", 0, 20))
			.thenReturn(new PageImpl<Entreprise>(List.of(e1)));

		mockMvc.perform(get("/api/entreprises").param("motCle", "Sof"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nom").value("Sofrecom"));
	}

	@Test
	void getEntrepriseExistanteRetourne200() throws Exception
	{
		Entreprise e = creerEntreprise(1L, "Sofrecom", "Informatique");
		when(entrepriseService.getEntreprise(1L)).thenReturn(e);

		mockMvc.perform(get("/api/entreprises/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.nom").value("Sofrecom"));
	}

	@Test
	void getEntrepriseInexistanteRetourne404() throws Exception
	{
		when(entrepriseService.getEntreprise(99L)).thenReturn(null);

		mockMvc.perform(get("/api/entreprises/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Entreprise introuvable"))
			.andExpect(jsonPath("$.statut").value(404));
	}

	@Test
	void creerEntrepriseValideRetourne201() throws Exception
	{
		Entreprise creee = creerEntreprise(5L, "Vermeg", "Fintech");
		when(entrepriseService.ajouterEntreprise(any(Entreprise.class))).thenReturn(creee);

		String json = "{\"nom\":\"Vermeg\",\"adresse\":\"Lac 1\",\"secteur\":\"Fintech\",\"email\":\"contact@vermeg.tn\"}";

		mockMvc.perform(post("/api/entreprises")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(5))
			.andExpect(jsonPath("$.nom").value("Vermeg"));
	}

	@Test
	void creerEntrepriseInvalideRetourne400() throws Exception
	{
		String jsonInvalide = "{\"nom\":\"A\",\"email\":\"email-invalide\"}";

		mockMvc.perform(post("/api/entreprises")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonInvalide))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Données invalides"))
			.andExpect(jsonPath("$.statut").value(400));

		verify(entrepriseService, never()).ajouterEntreprise(any());
	}

	@Test
	void modifierEntrepriseExistanteRetourne200() throws Exception
	{
		Entreprise existante = creerEntreprise(1L, "Sofrecom", "Informatique");
		when(entrepriseService.getEntreprise(1L)).thenReturn(existante);
		when(entrepriseService.modifierEntreprise(any(Entreprise.class))).thenReturn(existante);

		String json = "{\"nom\":\"Sofrecom\",\"adresse\":\"Tunis\",\"secteur\":\"Cloud\",\"email\":\"contact@sofrecom.tn\"}";

		mockMvc.perform(put("/api/entreprises/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.secteur").value("Cloud"));
	}

	@Test
	void supprimerEntrepriseSansStageRetourne204() throws Exception
	{
		Entreprise existante = creerEntreprise(1L, "Sofrecom", "Informatique");
		when(entrepriseService.getEntreprise(1L)).thenReturn(existante);

		mockMvc.perform(delete("/api/entreprises/1"))
			.andExpect(status().isNoContent());

		verify(entrepriseService).supprimerEntreprise(1L);
	}

	@Test
	void supprimerEntrepriseAvecStagesRetourne409() throws Exception
	{
		Entreprise existante = creerEntreprise(1L, "Sofrecom", "Informatique");
		existante.getStages().add(new Stage());
		when(entrepriseService.getEntreprise(1L)).thenReturn(existante);

		mockMvc.perform(delete("/api/entreprises/1"))
			.andExpect(status().isConflict());

		verify(entrepriseService, never()).supprimerEntreprise(any());
	}
}
