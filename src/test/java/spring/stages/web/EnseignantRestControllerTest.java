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

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(EnseignantRestController.class)
class EnseignantRestControllerTest
{
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEnseignantService enseignantService;

	@MockitoBean
	private IEtudiantService etudiantService;

	private Enseignant creerEnseignant(Long id, String nom, String prenom)
	{
		Enseignant e = new Enseignant();
		e.setId(id);
		e.setNom(nom);
		e.setPrenom(prenom);
		e.setEmail(prenom.toLowerCase() + "." + nom.toLowerCase() + "@univ.tn");
		e.setTelephone("22112233");
		e.setGrade("Maître-Assistant");
		e.setDepartement("Informatique");
		return e;
	}

	@Test
	void listerEnseignantsRetourne200() throws Exception
	{
		Enseignant e1 = creerEnseignant(1L, "Zayani", "Mohamed");
		when(enseignantService.listerEnseignants()).thenReturn(List.of(e1));

		mockMvc.perform(get("/api/enseignants"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].nom").value("Zayani"))
			.andExpect(jsonPath("$[0].departement").value("Informatique"));
	}

	@Test
	void chercherEnseignantsAvecMotCleRetourne200() throws Exception
	{
		Enseignant e1 = creerEnseignant(1L, "Zayani", "Mohamed");
		when(enseignantService.chercherEnseignants("Zay", 0, 20))
			.thenReturn(new PageImpl<Enseignant>(List.of(e1)));

		mockMvc.perform(get("/api/enseignants").param("motCle", "Zay"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nom").value("Zayani"));
	}

	@Test
	void getEnseignantExistantRetourne200() throws Exception
	{
		Enseignant e = creerEnseignant(1L, "Zayani", "Mohamed");
		when(enseignantService.getEnseignant(1L)).thenReturn(e);

		mockMvc.perform(get("/api/enseignants/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.grade").value("Maître-Assistant"));
	}

	@Test
	void getEnseignantInexistantRetourne404() throws Exception
	{
		when(enseignantService.getEnseignant(99L)).thenReturn(null);

		mockMvc.perform(get("/api/enseignants/99"))
			.andExpect(status().isNotFound());
	}

	@Test
	void listerEtudiantsParEnseignantRetourne200() throws Exception
	{
		Enseignant ens = creerEnseignant(1L, "Zayani", "Mohamed");
		Etudiant etu = new Etudiant();
		etu.setId(3L);
		etu.setNom("Triki");
		etu.setPrenom("Mohamed");
		etu.setMatricule("ETU003");
		etu.setEncadrant(ens);

		when(enseignantService.getEnseignant(1L)).thenReturn(ens);
		when(etudiantService.listerEtudiantsParEncadrant(1L)).thenReturn(List.of(etu));

		mockMvc.perform(get("/api/enseignants/1/etudiants"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(3))
			.andExpect(jsonPath("$[0].encadrantId").value(1));
	}

	@Test
	void creerEnseignantValideRetourne201() throws Exception
	{
		Enseignant cree = creerEnseignant(4L, "Gharbi", "Amira");
		when(enseignantService.ajouterEnseignant(any(Enseignant.class))).thenReturn(cree);

		String json = "{\"nom\":\"Gharbi\",\"prenom\":\"Amira\",\"email\":\"amira@univ.tn\",\"grade\":\"Professeur\",\"departement\":\"Informatique\"}";

		mockMvc.perform(post("/api/enseignants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(4))
			.andExpect(jsonPath("$.nom").value("Gharbi"));
	}

	@Test
	void creerEnseignantInvalideRetourne400() throws Exception
	{
		String jsonInvalide = "{\"nom\":\"A\",\"email\":\"mauvais-email\"}";

		mockMvc.perform(post("/api/enseignants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonInvalide))
			.andExpect(status().isBadRequest());

		verify(enseignantService, never()).ajouterEnseignant(any());
	}

	@Test
	void modifierEnseignantExistantRetourne200() throws Exception
	{
		Enseignant existant = creerEnseignant(1L, "Zayani", "Mohamed");
		when(enseignantService.getEnseignant(1L)).thenReturn(existant);
		when(enseignantService.modifierEnseignant(any(Enseignant.class))).thenReturn(existant);

		String json = "{\"nom\":\"Zayani\",\"prenom\":\"Mohamed\",\"email\":\"zayani@univ.tn\",\"grade\":\"Professeur\",\"departement\":\"Informatique\"}";

		mockMvc.perform(put("/api/enseignants/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.grade").value("Professeur"));
	}

	@Test
	void supprimerEnseignantExistantRetourne204() throws Exception
	{
		Enseignant existant = creerEnseignant(1L, "Zayani", "Mohamed");
		when(enseignantService.getEnseignant(1L)).thenReturn(existant);

		mockMvc.perform(delete("/api/enseignants/1"))
			.andExpect(status().isNoContent());

		verify(enseignantService).supprimerEnseignant(1L);
	}

	@Test
	void supprimerEnseignantInexistantRetourne404() throws Exception
	{
		when(enseignantService.getEnseignant(99L)).thenReturn(null);

		mockMvc.perform(delete("/api/enseignants/99"))
			.andExpect(status().isNotFound());

		verify(enseignantService, never()).supprimerEnseignant(any());
	}
}
