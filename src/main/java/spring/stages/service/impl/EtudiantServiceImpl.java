package spring.stages.service.impl;

import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;

@Service
public class EtudiantServiceImpl implements IEtudiantService
{
	@Autowired
	private EtudiantRepository etudiantRepository;

	@Autowired
	private EnseignantRepository enseignantRepository;

	@Autowired
	private IPersonneService personneService;

	@Override
	public Etudiant ajouterEtudiant(Etudiant e) {
		// compléter son compte pour s'authentifier
		personneService.preparerCompte(e, "ETUDIANT");
		return etudiantRepository.save(e);
	}

	@Override
	public boolean matriculeExiste(String matricule) {
		return etudiantRepository.existsByMatricule(matricule);
	}

	@Override
	public Etudiant modifierEtudiant(Etudiant e) {
		personneService.conserverCompte(e);
		return etudiantRepository.save(e);
	}

	@Override
	public void supprimerEtudiant(Long id) {
		etudiantRepository.deleteById(id);
	}

	@Override
	public Etudiant getEtudiant(Long id) {
		return etudiantRepository.findById(id).orElse(null);
	}

	@Override
	public List<Etudiant> listerEtudiants() {
		return etudiantRepository.findAll();
	}

	@Override
	public Page<Etudiant> chercherEtudiants(String mc, int page, int taille) {
		return etudiantRepository.findByNomContainingIgnoreCase(mc == null ? "" : mc,
				PageRequest.of(page, taille));
	}

	@Override
	public Etudiant affecterEncadrant(Long idEtudiant, Long idEnseignant) {
		Etudiant etudiant = etudiantRepository.findById(idEtudiant)
				.orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + idEtudiant));
		Enseignant enseignant = enseignantRepository.findById(idEnseignant)
				.orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + idEnseignant));
		etudiant.setEncadrant(enseignant);
		return etudiantRepository.save(etudiant);
	}

	@Override
	public List<Etudiant> listerEtudiantsParEncadrant(Long idEnseignant) {
		return etudiantRepository.findByEncadrant_Id(idEnseignant);
	}

	@Override
	public List<Etudiant> listerEtudiantsSansEncadrant() {
		return etudiantRepository.findByEncadrantIsNull();
	}
}
