package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import spring.stages.model.Enseignant;
import spring.stages.repository.EnseignantRepository;
import spring.stages.service.IEnseignantService;

@Service
public class EnseignantServiceImpl implements IEnseignantService
{
	@Autowired
	private EnseignantRepository enseignantRepository;

	@Override
	public Enseignant ajouterEnseignant(Enseignant e) {
		return enseignantRepository.save(e);
	}

	@Override
	public Enseignant modifierEnseignant(Enseignant e) {
		return enseignantRepository.save(e);
	}

	@Override
	public void supprimerEnseignant(Long id) {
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
}
