package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

// Les filtres des listes. Les noms contiennent "Zfiltre" pour ne pas compter d'autres données.
@SpringBootTest
@Transactional
class FiltresRepositoryTest
{
	private static final PageRequest PAGE = PageRequest.of(0, 10);

	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EnseignantRepository enseignantRepos;

	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Autowired
	private StageRepository stageRepos;

	private Enseignant encadrant;
	private Entreprise entreprise;

	@BeforeEach
	void preparerDonnees()
	{
		encadrant = enseignantRepos.save(new Enseignant("Zfiltre A", "Ali", null, null, "Zgrade1", "Zdep1"));
		enseignantRepos.save(new Enseignant("Zfiltre B", "Sami", null, null, "Zgrade2", "Zdep1"));
		// département et grade non renseignés
		enseignantRepos.save(new Enseignant("Zfiltre C", "Mona", null, null, "", null));

		entreprise = creerEntreprise("Zfiltre E1", "Zsecteur1");
		Entreprise autre = creerEntreprise("Zfiltre E2", "Zsecteur2");
		creerEntreprise("Zfiltre E3", "Zsecteur1");

		Etudiant e1 = creerEtudiant("Zfiltre 1", "ZF1", "Zniv1", encadrant);
		Etudiant e2 = creerEtudiant("Zfiltre 2", "ZF2", "Zniv1", encadrant);
		creerEtudiant("Zfiltre 3", "ZF3", "Zniv2", encadrant);
		creerEtudiant("Zfiltre 4", "ZF4", "Zniv2", null);

		creerStage("Zfiltre S1", e1, entreprise, "2026-02-01", Stage.EN_COURS);
		creerStage("Zfiltre S2", e2, autre, "2026-03-01", Stage.TERMINE);
	}

	@Test
	void filtrerEtudiants()
	{
		assertEquals(4, etudiantRepos.filtrer("zfiltre", "Tous", "Tous", PAGE).getTotalElements());
		assertEquals(2, etudiantRepos.filtrer("zfiltre", "Zniv2", "Tous", PAGE).getTotalElements());
		assertEquals(3, etudiantRepos.filtrer("zfiltre", "Tous", "Affectes", PAGE).getTotalElements());
		assertEquals(1, etudiantRepos.filtrer("zfiltre", "Zniv2", "NonAffectes", PAGE).getTotalElements());
		assertEquals(List.of("Zniv1", "Zniv2"),
				etudiantRepos.listerNiveaux().stream().filter(n -> n.startsWith("Zniv")).toList());
	}

	@Test
	void filtrerEtudiantsDUnEncadrant()
	{
		Long id = encadrant.getId();
		assertEquals(3, etudiantRepos.filtrerParEncadrant(id, "", "Tous").size());
		assertEquals(1, etudiantRepos.filtrerParEncadrant(id, "", Stage.EN_COURS).size());
		assertEquals("ZF3", etudiantRepos.filtrerParEncadrant(id, "", "SansStage").get(0).getMatricule());
		assertEquals(0, etudiantRepos.filtrerParEncadrant(id, "Zfiltre 4", "Tous").size());
	}

	@Test
	void filtrerEnseignants()
	{
		assertEquals(3, enseignantRepos.filtrer("zfiltre", "Tous", "Tous", "Tous", PAGE).getTotalElements());
		assertEquals(2, enseignantRepos.filtrer("zfiltre", "Zdep1", "Tous", "Tous", PAGE).getTotalElements());
		assertEquals(1, enseignantRepos.filtrer("zfiltre", "Zdep1", "Zgrade2", "Tous", PAGE).getTotalElements());
		assertEquals(1, enseignantRepos.filtrer("zfiltre", "Tous", "Tous", "AvecEtudiants", PAGE).getTotalElements());
		assertEquals(2, enseignantRepos.filtrer("zfiltre", "Tous", "Tous", "SansEtudiants", PAGE).getTotalElements());
		// les valeurs vides ne sont pas proposées
		assertEquals(0, enseignantRepos.listerGrades().stream().filter(String::isEmpty).count());
	}

	@Test
	void filtrerEntreprises()
	{
		assertEquals(3, entrepriseRepos.filtrer("zfiltre", "Tous", "Tous", PAGE).getTotalElements());
		assertEquals(1, entrepriseRepos.filtrer("zfiltre", "Zsecteur2", "Tous", PAGE).getTotalElements());
		assertEquals(2, entrepriseRepos.filtrer("zfiltre", "Tous", "AvecStages", PAGE).getTotalElements());
		assertEquals(1, entrepriseRepos.filtrer("zfiltre", "Tous", "SansStages", PAGE).getTotalElements());
	}

	@Test
	void filtrerStages()
	{
		assertEquals(2, compterStages("Tous", null, null, null));
		assertEquals(1, compterStages(Stage.TERMINE, null, null, null));
		assertEquals(1, compterStages("Tous", entreprise.getId(), null, null));
		// à partir d'une date, jusqu'à une date, entre deux dates (dates incluses)
		assertEquals(1, compterStages("Tous", null, "2026-03-01", null));
		assertEquals(1, compterStages("Tous", null, null, "2026-02-01"));
		assertEquals(2, compterStages("Tous", null, "2026-02-01", "2026-03-01"));
		assertEquals(0, compterStages("Tous", null, "2026-02-02", "2026-02-28"));
	}

	private long compterStages(String statut, Long idEntreprise, String du, String au) {
		return stageRepos.filtrer("zfiltre", statut, idEntreprise, du == null ? null : Date.valueOf(du),
				au == null ? null : Date.valueOf(au), PAGE).getTotalElements();
	}

	private Entreprise creerEntreprise(String nom, String secteur) {
		Entreprise e = new Entreprise();
		e.setNom(nom);
		e.setSecteur(secteur);
		return entrepriseRepos.save(e);
	}

	private Etudiant creerEtudiant(String nom, String matricule, String niveau, Enseignant ens) {
		Etudiant e = new Etudiant(nom, "Test", null, null, matricule, niveau);
		e.setEncadrant(ens);
		return etudiantRepos.save(e);
	}

	private void creerStage(String sujet, Etudiant e, Entreprise en, String debut, String statut) {
		Stage s = new Stage();
		s.setSujet(sujet);
		s.setEtudiant(e);
		s.setEntreprise(en);
		s.setDateDebut(Date.valueOf(debut));
		s.setDateFin(Date.valueOf("2026-06-30"));
		s.setStatut(statut);
		stageRepos.save(s);
	}
}
