package spring.stages.service.impl;

import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IPersonneService;

@Service
public class EnseignantServiceImpl implements IEnseignantService
{
	@Autowired
	private EnseignantRepository enseignantRepository;

	@Autowired
	private EtudiantRepository etudiantRepository;

	@Autowired
	private IPersonneService personneService;

	@Override
	public Enseignant ajouterEnseignant(Enseignant e) {
		// compléter son compte pour s'authentifier
		personneService.preparerCompte(e, "ENSEIGNANT");
		return enseignantRepository.save(e);
	}

	@Override
	public Enseignant modifierEnseignant(Enseignant e) {
		personneService.conserverCompte(e);
		return enseignantRepository.save(e);
	}

	@Override
	@Transactional
	public void supprimerEnseignant(Long id) {
		// détacher les étudiants encadrés : ils n'auront plus d'encadrant
		for (Etudiant e : etudiantRepository.findByEncadrant_Id(id)) {
			e.setEncadrant(null);
			etudiantRepository.save(e);
		}
		enseignantRepository.deleteById(id);
	}

	@Override
	public Enseignant getEnseignant(Long id) {
		return enseignantRepository.findById(id).orElse(null);
	}

	@Override
	public List<Enseignant> listerEnseignants() {
		return enseignantRepository.findAll();
	}

	@Override
	public Page<Enseignant> chercherEnseignants(String mc, int page, int taille) {
		return enseignantRepository.findByNomContainingIgnoreCase(mc == null ? "" : mc,
				PageRequest.of(page, taille));
	}

	@Override
	public Page<Enseignant> filtrerEnseignants(String mc, String departement, String grade, String encadrement,
			int page, int taille) {
		return enseignantRepository.filtrer(mc, departement, grade, encadrement, PageRequest.of(page, taille));
	}

	@Override
	public List<String> listerDepartements() {
		return enseignantRepository.listerDepartements();
	}

	@Override
	public List<String> listerGrades() {
		return enseignantRepository.listerGrades();
	}
}
