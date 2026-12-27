package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.service.IEntrepriseService;

@Service
public class EntrepriseServiceImpl implements IEntrepriseService
{
	@Autowired
	private EntrepriseRepository entrepriseRepository;

	@Override
	public Entreprise ajouterEntreprise(Entreprise e) {
		return entrepriseRepository.save(e);
	}

	@Override
	public Entreprise modifierEntreprise(Entreprise e) {
		return entrepriseRepository.save(e);
	}

	@Override
	public void supprimerEntreprise(Long id) {
		entrepriseRepository.deleteById(id);
	}

	@Override
	public Entreprise getEntreprise(Long id) {
		return entrepriseRepository.findById(id).orElse(null);
	}

	@Override
	public List<Entreprise> listerEntreprises() {
		return entrepriseRepository.findAll();
	}

	@Override
	public Page<Entreprise> chercherEntreprises(String mc, int page, int taille) {
		return entrepriseRepository.findByNomContainingIgnoreCase(mc == null ? "" : mc,
				PageRequest.of(page, taille));
	}

	@Override
	public Page<Entreprise> filtrerEntreprises(String mc, String secteur, String accueil, int page, int taille) {
		return entrepriseRepository.filtrer(mc, secteur, accueil, PageRequest.of(page, taille));
	}

	@Override
	public List<String> listerSecteurs() {
		return entrepriseRepository.listerSecteurs();
	}
}
