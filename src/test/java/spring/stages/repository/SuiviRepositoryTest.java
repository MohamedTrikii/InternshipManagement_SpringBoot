package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;

@SpringBootTest
@Transactional
class SuiviRepositoryTest
{
	@Autowired
	private StageRepository stageRepos;

	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Autowired
	private ReunionRepository reunionRepos;

	@Autowired
	private ObservationRepository observationRepos;

	@Autowired
	private EtapeStageRepository etapeStageRepos;

	@Autowired
	private LivrableRepository livrableRepos;

	@Test
	void testRequetesSuiviStageReunionsObservationsEtapesLivrables()
	{
		// préparer un stage de référence
		Etudiant etudiant = etudiantRepos.save(
				new Etudiant("Kallel", "Amina", "amina@iit.tn", "50444555", "MAT020", "GLID3"));
		Entreprise entreprise = new Entreprise();
		entreprise.setNom("Telnet");
		entreprise = entrepriseRepos.save(entreprise);

		Stage stage = new Stage();
		stage.setSujet("Plateforme IoT industrielle");
		stage.setDateDebut(Date.valueOf("2026-02-01"));
		stage.setDateFin(Date.valueOf("2026-05-30"));
		stage.setStatut(Stage.EN_COURS);
		stage.setEtudiant(etudiant);
		stage.setEntreprise(entreprise);
		stage = stageRepos.save(stage);

		// tester les réunions et la recherche entre deux dates
		Reunion r1 = new Reunion();
		r1.setDateReunion(Date.valueOf("2026-02-15"));
		r1.setSujet("Réunion de cadrage");
		r1.setStage(stage);
		reunionRepos.save(r1);

		List<Reunion> reunions = reunionRepos.findByStage_IdOrderByDateReunionAsc(stage.getId());
		assertTrue(reunions.size() == 1);
		assertTrue(reunionRepos.countByStage_Id(stage.getId()) == 1);

		List<Reunion> reunionsPeriode = reunionRepos.findByStage_IdAndDateReunionBetweenOrderByDateReunionAsc(
				stage.getId(), Date.valueOf("2026-02-01"), Date.valueOf("2026-02-28"));
		assertTrue(reunionsPeriode.size() == 1);

		// tester les observations
		Observation obs = new Observation();
		obs.setDateObservation(Date.valueOf("2026-02-20"));
		obs.setContenu("Bon avancement sur le module d'acquisition");
		obs.setStage(stage);
		observationRepos.save(obs);

		assertTrue(observationRepos.findByStage_IdOrderByDateObservationAsc(stage.getId()).size() == 1);
		assertTrue(observationRepos.countByStage_Id(stage.getId()) == 1);

		// tester les étapes de stage
		EtapeStage etape = new EtapeStage();
		etape.setLibelle("Conception UML");
		etape.setAvancement(100);
		etape.setValidee(true);
		etape.setDateDeclaration(Date.valueOf("2026-02-18"));
		etape.setStage(stage);
		etapeStageRepos.save(etape);

		assertTrue(etapeStageRepos.findByStage_IdAndValidee(stage.getId(), true).size() == 1);
		assertTrue(etapeStageRepos.countByValidee(true) >= 1);

		// tester les livrables
		Livrable liv = new Livrable();
		liv.setTitre("Dossier d'architecture");
		liv.setLien("https://github.com/exemple/iot-stage");
		liv.setDateDepot(Date.valueOf("2026-02-25"));
		liv.setStage(stage);
		livrableRepos.save(liv);

		assertTrue(livrableRepos.findByStage_IdOrderByDateDepotAsc(stage.getId()).size() == 1);
		assertTrue(livrableRepos.countByStage_Id(stage.getId()) == 1);
	}
}
