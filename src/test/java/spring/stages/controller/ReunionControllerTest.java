package spring.stages.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

@ExtendWith(MockitoExtension.class)
class ReunionControllerTest
{
	@Mock
	private IReunionService reunionService;

	@Mock
	private IStageService stageService;

	@InjectMocks
	private ReunionController controller;

	private MockHttpSession session;

	@BeforeEach
	void connecterEnseignant() {
		session = new MockHttpSession();
		session.setAttribute("profil", "ENSEIGNANT");
		session.setAttribute("idUtilisateur", 1L);
	}

	@Test
	void seulEncadrantEstAccepte() {
		assertTrue(VerificationAcces.estEncadrant(session, creerStage(1L)));
		assertFalse(VerificationAcces.estEncadrant(session, creerStage(2L)));
		assertFalse(VerificationAcces.estEncadrant(session, (Stage) null));
		session.setAttribute("profil", "ETUDIANT");
		assertFalse(VerificationAcces.estEncadrant(session, creerStage(1L)));
	}

	@Test
	void updateRefuseLaReunionDUnAutreEnseignant() {
		when(reunionService.getReunion(5L)).thenReturn(creerReunion(2L));

		assertEquals("redirect:/enseignant/etudiants", modifier(creerReunion(1L)));
		verify(reunionService, never()).modifierReunion(any());
	}

	@Test
	void updateEnregistreLaReunionDeLEncadrant() {
		when(reunionService.getReunion(5L)).thenReturn(creerReunion(1L));
		Reunion reunion = creerReunion(1L);

		assertEquals("redirect:/enseignant/suivi?id=10", modifier(reunion));
		verify(reunionService).modifierReunion(reunion);
	}

	private String modifier(Reunion r) {
		return controller.update(new ExtendedModelMap(), session, r, new BeanPropertyBindingResult(r, "reunion"));
	}

	private Reunion creerReunion(Long idEnseignant) {
		Reunion r = new Reunion();
		r.setId(5L);
		r.setStage(creerStage(idEnseignant));
		return r;
	}

	private Stage creerStage(Long idEnseignant) {
		Enseignant enseignant = new Enseignant();
		enseignant.setId(idEnseignant);
		Etudiant etudiant = new Etudiant();
		etudiant.setId(10L);
		etudiant.setEncadrant(enseignant);
		Stage s = new Stage();
		s.setEtudiant(etudiant);
		return s;
	}
}
