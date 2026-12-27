package spring.stages.service.impl;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.model.Stage;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;
import spring.stages.service.IStageService;

@Service
public class StageServiceImpl implements IStageService
{
	@Autowired
	private StageRepository stageRepository;

	@Autowired
	private EtudiantRepository etudiantRepository;

	@Override
	public Stage ajouterStage(Stage s) {
		return stageRepository.save(s);
	}

	@Override
	public Stage modifierStage(Stage s) {
		return stageRepository.save(s);
	}

	@Override
	@Transactional
	public void supprimerStage(Long id) {
		// détacher l'étudiant : sinon il référence encore le stage supprimé (erreur Hibernate)
		Stage s = stageRepository.findById(id).orElse(null);
		if (s != null && s.getEtudiant() != null)
			s.getEtudiant().setStage(null);
		stageRepository.deleteById(id);
	}

	@Override
	public Stage getStage(Long id) {
		return stageRepository.findById(id).orElse(null);
	}

	@Override
	public List<Stage> listerStages() {
		return stageRepository.findAll();
	}

	@Override
	public Page<Stage> chercherStages(String mc, String statut, int page, int taille) {
		return stageRepository.chercher(mc == null ? "" : mc, statut, PageRequest.of(page, taille));
	}

	@Override
	public Stage getStageParEtudiant(Long idEtudiant) {
		return stageRepository.findByEtudiant_Id(idEtudiant);
	}

	@Override
	public Map<String, Long> compterStagesParStatut() {
		Map<String, Long> resultats = new LinkedHashMap<>();
		for (Object[] ligne : stageRepository.compterParStatut()) {
			resultats.put((String) ligne[0], (Long) ligne[1]);
		}
		return resultats;
	}

	@Override
	public Map<String, Long> compterStagesParEntreprise() {
		Map<String, Long> resultats = new LinkedHashMap<>();
		for (Object[] ligne : stageRepository.compterParEntreprise()) {
			resultats.put((String) ligne[0], (Long) ligne[1]);
		}
		return resultats;
	}

	@Override
	public long compterEtudiantsSansEncadrant() {
		return etudiantRepository.countByEncadrantIsNull();
	}

	@Override
	public Page<Stage> filtrerStages(String mc, String statut, Long idEntreprise, Date dateDu, Date dateAu,
			int page, int taille) {
		return stageRepository.filtrer(mc, statut, idEntreprise, dateDu, dateAu, PageRequest.of(page, taille));
	}
}
