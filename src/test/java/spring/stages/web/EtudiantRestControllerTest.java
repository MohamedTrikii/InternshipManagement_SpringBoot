package spring.stages.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

import jakarta.persistence.EntityNotFoundException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEtudiantService;

@AutoConfigureMockMvc(addFilters = false) // la sécurité est testée dans SecurityConfigTest
@WebMvcTest(EtudiantRestController.class)
class EtudiantRestControllerTest
{
	// en-tête envoyé par un vrai navigateur
	private static final String ACCEPT_NAVIGATEUR = "text/html,application/xhtml+xml,*/*;q=0.8";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private IEtudiantService etudiantService;

	private Etudiant creerEtudiant(Long id, String nom, String prenom, String matricule)
	{
		Etudiant e = new Etudiant();
		e.setId(id);
		e.setNom(nom);
		e.setPrenom(prenom);
		e.setEmail(prenom.toLowerCase() + "." + nom.toLowerCase() + "@univ.tn");
		e.setTelephone("20123456");
		e.setMatricule(matricule);
		e.setNiveau("2A");
		return e;
	}

	@Test
	void listerEtudiantsRetourne200() throws Exception
	{
		Etudiant e1 = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		when(etudiantService.listerEtudiants()).thenReturn(List.of(e1));

		mockMvc.perform(get("/api/etudiants"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].nom").value("Ben Ali"))
			.andExpect(jsonPath("$[0].matricule").value("ETU001"));
	}

	@Test
	void chercherEtudiantsAvecMotCleRetourne200() throws Exception
	{
		Etudiant e1 = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		when(etudiantService.chercherEtudiants("Ali", 0, 20)).thenReturn(new PageImpl<Etudiant>(List.of(e1)));

		mockMvc.perform(get("/api/etudiants").param("motCle", "Ali"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nom").value("Ben Ali"));
	}

	@Test
	void listerEtudiantsSansEncadrantRetourne200() throws Exception
	{
		Etudiant e1 = creerEtudiant(2L, "Trabelsi", "Ines", "ETU002");
		when(etudiantService.listerEtudiantsSansEncadrant()).thenReturn(List.of(e1));

		mockMvc.perform(get("/api/etudiants/sans-encadrant"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(2));
	}

	@Test
	void getEtudiantIdInvalideRetourne400() throws Exception
	{
		mockMvc.perform(get("/api/etudiants/abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Paramètre invalide : id"))
			.andExpect(jsonPath("$.statut").value(400));
	}

	@Test
	void methodeNonAutoriseeRetourne405() throws Exception
	{
		mockMvc.perform(delete("/api/etudiants"))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(jsonPath("$.message").value("Méthode non autorisée"))
			.andExpect(jsonPath("$.statut").value(405));
	}

	@Test
	void urlInconnueApiRetourne404Json() throws Exception
	{
		mockMvc.perform(get("/api/inexistant").header("Accept", ACCEPT_NAVIGATEUR))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.statut").value(404));
	}

	@Test
	void pageInconnueNeRetournePasDeJson() throws Exception
	{
		// hors de /api, l'exception est relancée : Spring Boot affiche error.html
		mockMvc.perform(get("/page-inexistante").header("Accept", ACCEPT_NAVIGATEUR))
			.andExpect(status().isNotFound())
			.andExpect(content().string(""));
	}

	@Test
	void getEtudiantExistantRetourne200() throws Exception
	{
		Etudiant e = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		when(etudiantService.getEtudiant(1L)).thenReturn(e);

		mockMvc.perform(get("/api/etudiants/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.prenom").value("Sami"));
	}

	@Test
	void getEtudiantInexistantRetourne404() throws Exception
	{
		when(etudiantService.getEtudiant(99L)).thenReturn(null);

		mockMvc.perform(get("/api/etudiants/99"))
			.andExpect(status().isNotFound());
	}

	@Test
	void creerEtudiantValideRetourne201() throws Exception
	{
		Etudiant cree = creerEtudiant(10L, "Kallel", "Youssef", "ETU010");
		when(etudiantService.ajouterEtudiant(any(Etudiant.class))).thenReturn(cree);

		String json = "{\"nom\":\"Kallel\",\"prenom\":\"Youssef\",\"email\":\"youssef@univ.tn\",\"matricule\":\"ETU010\",\"niveau\":\"2A\"}";

		mockMvc.perform(post("/api/etudiants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(10))
			.andExpect(jsonPath("$.nom").value("Kallel"));
	}

	@Test
	void creerEtudiantInvalideRetourne400() throws Exception
	{
		String jsonInvalide = "{\"nom\":\"A\",\"email\":\"email-invalide\"}";

		mockMvc.perform(post("/api/etudiants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonInvalide))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Données invalides"))
			.andExpect(jsonPath("$.statut").value(400));

		verify(etudiantService, never()).ajouterEtudiant(any());
	}

	@Test
	void modifierEtudiantExistantRetourne200() throws Exception
	{
		Etudiant existant = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		when(etudiantService.getEtudiant(1L)).thenReturn(existant);
		when(etudiantService.modifierEtudiant(any(Etudiant.class))).thenReturn(existant);

		String json = "{\"nom\":\"Ben Ali\",\"prenom\":\"Sami\",\"email\":\"sami@univ.tn\",\"matricule\":\"ETU001\",\"niveau\":\"3A\"}";

		mockMvc.perform(put("/api/etudiants/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.niveau").value("3A"));
	}

	@Test
	void modifierEtudiantInexistantRetourne404() throws Exception
	{
		when(etudiantService.getEtudiant(99L)).thenReturn(null);

		String json = "{\"nom\":\"Ben Ali\",\"prenom\":\"Sami\",\"matricule\":\"ETU001\"}";

		mockMvc.perform(put("/api/etudiants/99")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isNotFound());
	}

	@Test
	void supprimerEtudiantSansStageRetourne204() throws Exception
	{
		Etudiant existant = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		when(etudiantService.getEtudiant(1L)).thenReturn(existant);

		mockMvc.perform(delete("/api/etudiants/1"))
			.andExpect(status().isNoContent());

		verify(etudiantService).supprimerEtudiant(1L);
	}

	@Test
	void supprimerEtudiantAvecStageRetourne409() throws Exception
	{
		Etudiant existant = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		existant.setStage(new Stage());
		when(etudiantService.getEtudiant(1L)).thenReturn(existant);

		mockMvc.perform(delete("/api/etudiants/1"))
			.andExpect(status().isConflict());

		verify(etudiantService, never()).supprimerEtudiant(any());
	}

	@Test
	void affecterEncadrantRetourne200() throws Exception
	{
		Enseignant encadrant = new Enseignant();
		encadrant.setId(5L);
		encadrant.setNom("Zayani");
		encadrant.setPrenom("Mohamed");

		Etudiant affecte = creerEtudiant(1L, "Ben Ali", "Sami", "ETU001");
		affecte.setEncadrant(encadrant);

		when(etudiantService.affecterEncadrant(1L, 5L)).thenReturn(affecte);

		mockMvc.perform(put("/api/etudiants/1/encadrant/5"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.encadrantId").value(5))
			.andExpect(jsonPath("$.encadrantNom").value("Mohamed Zayani"));
	}

	@Test
	void affecterEncadrantAvecIdInvalideRetourne400() throws Exception
	{
		mockMvc.perform(put("/api/etudiants/1/encadrant/abc"))
			.andExpect(status().isBadRequest());

		verify(etudiantService, never()).affecterEncadrant(any(), any());
	}

	@Test
	void affecterEncadrantIntrouvableRetourne404() throws Exception
	{
		when(etudiantService.affecterEncadrant(1L, 99L))
			.thenThrow(new EntityNotFoundException("Enseignant introuvable : 99"));

		mockMvc.perform(put("/api/etudiants/1/encadrant/99"))
			.andExpect(status().isNotFound());
	}
}
