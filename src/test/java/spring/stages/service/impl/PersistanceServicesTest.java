package spring.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

@SpringBootTest
@Transactional
class PersistanceServicesTest
{
	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEntrepriseService entrepriseService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeStageService;

	@Test
	void testCycleCompletAffectationStageEtValidationEtape()
	{
		// 1. Créer enseignant, étudiant et entreprise via les services
		Enseignant enseignant = enseignantService.ajouterEnseignant(
				new Enseignant("Ben Ali", "Sami", "sami@iit.tn", "22111222", "Professeur", "Génie Logiciel"));
		Etudiant etudiant = etudiantService.ajouterEtudiant(
				new Etudiant("Masmoudi", "Ibrahim", "ibrahim@iit.tn", "50555666", "MAT030", "GLID3"));

		Entreprise entreprise = new Entreprise();
		entreprise.setNom("Sofrecom");
		entreprise.setSecteur("IT");
		entreprise = entrepriseService.ajouterEntreprise(entreprise);

		// 2. Affecter l'enseignant encadrant à l'étudiant
		Etudiant etudiantAffecte = etudiantService.affecterEncadrant(etudiant.getId(), enseignant.getId());
		assertTrue(etudiantAffecte.getEncadrant() != null);
		assertTrue(etudiantAffecte.getEncadrant().getId().equals(enseignant.getId()));

		// 3. Créer un stage pour cet étudiant
		Stage stage = new Stage();
		stage.setSujet("Conteneurisation et CI/CD Spring Boot");
		stage.setDateDebut(Date.valueOf("2026-03-01"));
		stage.setDateFin(Date.valueOf("2026-06-30"));
		stage.setStatut(Stage.EN_COURS);
		stage.setEtudiant(etudiantAffecte);
		stage.setEntreprise(entreprise);
		stage = stageService.ajouterStage(stage);

		assertTrue(stageService.getStageParEtudiant(etudiant.getId()) != null);
		assertTrue(stageService.compterStagesParStatut().get(Stage.EN_COURS) >= 1);

		// 4. Déclarer puis valider une étape de stage
		EtapeStage etape = new EtapeStage();
		etape.setLibelle("Dockerisation de l'application");
		etape.setAvancement(100);
		etape.setStage(stage);
		etape = etapeStageService.declarerAvancement(etape);

		assertTrue(etape.getDateDeclaration() != null);
		assertTrue(!etape.isValidee());

		EtapeStage etapeValidee = etapeStageService.validerEtape(etape.getId());
		assertTrue(etapeValidee.isValidee());
		assertTrue(etapeValidee.getDateValidation() != null);
	}
}
