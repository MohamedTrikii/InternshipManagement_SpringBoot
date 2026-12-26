package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

@SpringBootTest
@Transactional
class StageRepositoryTest
{
	@Autowired
	private StageRepository stageRepos;

	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Test
	void testRequetesStageEtRelationsEtudiantEntreprise()
	{
		// préparer un étudiant et une entreprise
		Etudiant etudiant = etudiantRepos.save(
				new Etudiant("Kammoun", "Tasnime", "tasnime@iit.tn", "50222333", "MAT010", "GLID3"));

		Entreprise entreprise = new Entreprise();
		entreprise.setNom("Vermeg");
		entreprise.setSecteur("FinTech");
		entreprise.setAdresse("Lac 2, Tunis");
		entreprise = entrepriseRepos.save(entreprise);

		// créer et enregistrer un stage lié à l'étudiant et à l'entreprise
		Stage stage = new Stage();
		stage.setSujet("Portail Spring Boot de suivi");
		stage.setDescription("Développement backend et API REST");
		stage.setDateDebut(Date.valueOf("2026-02-01"));
		stage.setDateFin(Date.valueOf("2026-06-01"));
		stage.setStatut(Stage.EN_COURS);
		stage.setEtudiant(etudiant);
		stage.setEntreprise(entreprise);
		stage = stageRepos.save(stage);

		// vérifier les relations et les méthodes de recherche personnalisées
		Stage parEtudiant = stageRepos.findByEtudiant_Id(etudiant.getId());
		assertTrue(parEtudiant != null);
		assertTrue(parEtudiant.getId().equals(stage.getId()));
		assertTrue(parEtudiant.getEntreprise().getNom().equals("Vermeg"));

		List<Stage> parEntreprise = stageRepos.findByEntreprise_Id(entreprise.getId());
		assertTrue(parEntreprise.size() == 1);

		Page<Stage> recherche = stageRepos.chercher("Spring", Stage.EN_COURS, PageRequest.of(0, 10));
		assertTrue(recherche.getTotalElements() == 1);

		Page<Stage> parStatut = stageRepos.findByStatut(Stage.EN_COURS, PageRequest.of(0, 10));
		assertTrue(parStatut.getTotalElements() >= 1);

		Page<Stage> parSujetLike = stageRepos.findBySujetLike("%Spring%", PageRequest.of(0, 10));
		assertTrue(parSujetLike.getTotalElements() >= 1);

		assertTrue(stageRepos.countByStatut(Stage.EN_COURS) >= 1);
		assertTrue(!stageRepos.compterParStatut().isEmpty());
		assertTrue(!stageRepos.compterParEntreprise().isEmpty());
	}
}
