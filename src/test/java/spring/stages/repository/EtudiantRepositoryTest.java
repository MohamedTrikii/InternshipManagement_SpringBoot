package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;

@SpringBootTest
@Transactional
class EtudiantRepositoryTest
{
	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EnseignantRepository enseignantRepos;

	@Test
	void testEnregistrerEtChercherEtudiantParNomEtEncadrant()
	{
		// préparer un enseignant et deux étudiants (un affecté, un sans encadrant)
		Enseignant encadrant = enseignantRepos.save(
				new Enseignant("Zayani", "Mohamed", "zayani@iit.tn", "21000111", "Maître-Assistant", "Informatique"));

		Etudiant e1 = new Etudiant("Triki", "Mohamed", "triki@iit.tn", "50111222", "MAT001", "GLID3");
		e1.setEncadrant(encadrant);
		e1 = etudiantRepos.save(e1);

		Etudiant e2 = new Etudiant("Bouaziz", "Salma", "salma@iit.tn", "50333444", "MAT002", "GLID2");
		e2 = etudiantRepos.save(e2);

		// vérifier la recherche insensible à la casse et par LIKE
		Page<Etudiant> parNom = etudiantRepos.findByNomContainingIgnoreCase("trik", PageRequest.of(0, 10));
		assertTrue(parNom.getTotalElements() >= 1);
		assertTrue(parNom.getContent().get(0).getEncadrant() != null);
		assertTrue(parNom.getContent().get(0).getEncadrant().getId().equals(encadrant.getId()));

		Page<Etudiant> parLike = etudiantRepos.findByNomLike("%Triki%", PageRequest.of(0, 10));
		assertTrue(parLike.getTotalElements() >= 1);

		// vérifier le filtrage par niveau et par encadrant
		Page<Etudiant> parNiveau = etudiantRepos.findByNiveau("GLID3", PageRequest.of(0, 10));
		assertTrue(parNiveau.getTotalElements() >= 1);

		List<Etudiant> parEncadrant = etudiantRepos.findByEncadrant_Id(encadrant.getId());
		assertTrue(parEncadrant.size() == 1);
		assertTrue(parEncadrant.get(0).getId().equals(e1.getId()));

		// vérifier les étudiants sans encadrant
		List<Etudiant> sansEncadrant = etudiantRepos.findByEncadrantIsNull();
		assertTrue(sansEncadrant.size() >= 1);
		assertTrue(etudiantRepos.countByEncadrantIsNull() >= 1);
		assertTrue(e2.getEncadrant() == null);
	}
}
