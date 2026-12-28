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
import spring.stages.model.EtapeStage;
import spring.stages.model.Stage;
import spring.stages.repository.EtapeStageRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;
import spring.stages.service.IStageService;
import spring.stages.service.WorkflowException;

@Service
public class StageServiceImpl implements IStageService
{
	@Autowired
	private StageRepository stageRepository;

	@Autowired
	private EtapeStageRepository etapeStageRepository;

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

	// EN_ATTENTE -> EN_COURS : il faut un étudiant et un encadrant pour le suivi
	@Override
	@Transactional
	public Stage demarrerStage(Long id) {
		Stage s = chercherStage(id);
		if (!Stage.EN_ATTENTE.equals(s.getStatut()))
			throw new WorkflowException("Seul un stage en attente peut être démarré");
		if (s.getEtudiant() == null)
			throw new WorkflowException("Impossible de démarrer : aucun étudiant n'est affecté à ce stage");
		if (s.getEtudiant().getEncadrant() == null)
			throw new WorkflowException("Impossible de démarrer : l'étudiant n'a pas d'encadrant");
		s.setStatut(Stage.EN_COURS);
		return stageRepository.save(s);
	}

	// EN_ATTENTE -> EN_COURS automatiquement, à la date de début (appelée par WorkflowAutomatique)
	@Override
	@Transactional
	public int demarrerStagesPrevus() {
		List<Stage> stages = stageRepository.listerStagesADemarrer(new Date());
		for (Stage s : stages) {
			demarrerStage(s.getId());
		}
		return stages.size();
	}

	// EN_COURS -> TERMINE : toutes les étapes doivent être validées
	@Override
	@Transactional
	public Stage terminerStage(Long id) {
		Stage s = chercherStage(id);
		if (!Stage.EN_COURS.equals(s.getStatut()))
			throw new WorkflowException("Seul un stage en cours peut être terminé");
		List<EtapeStage> etapes = etapeStageRepository.findByStage_IdOrderByDateDeclarationAsc(id);
		if (etapes.isEmpty())
			throw new WorkflowException("Impossible de terminer : aucune étape n'est déclarée");
		for (EtapeStage et : etapes) {
			if (!et.isValidee())
				throw new WorkflowException("Impossible de terminer : l'étape « " + et.getLibelle() + " » n'est pas validée");
		}
		s.setStatut(Stage.TERMINE);
		return stageRepository.save(s);
	}

	// EN_COURS -> TERMINE automatiquement, après la date de fin (appelée par WorkflowAutomatique)
	// s'il reste une étape non validée, le stage reste en cours : l'encadrant la valide ou prolonge le stage
	@Override
	@Transactional
	public int terminerStagesPrevus() {
		List<Stage> stages = stageRepository.listerStagesATerminer(new Date());
		for (Stage s : stages) {
			terminerStage(s.getId());
		}
		return stages.size();
	}

	// le stage reste EN_COURS, avec une nouvelle date de fin
	@Override
	@Transactional
	public Stage prolongerStage(Long id, Date nouvelleDateFin) {
		Stage s = chercherStage(id);
		if (!Stage.EN_COURS.equals(s.getStatut()))
			throw new WorkflowException("Seul un stage en cours peut être prolongé");
		if (nouvelleDateFin == null || !nouvelleDateFin.after(s.getDateFin()))
			throw new WorkflowException("La nouvelle date de fin doit être après la date de fin actuelle");
		s.setDateFin(nouvelleDateFin);
		return stageRepository.save(s);
	}

	// EN_ATTENTE ou EN_COURS -> ANNULE
	@Override
	@Transactional
	public Stage annulerStage(Long id) {
		Stage s = chercherStage(id);
		if (s.estCloture())
			throw new WorkflowException("Un stage terminé ou déjà annulé ne peut pas être annulé");
		s.setStatut(Stage.ANNULE);
		return stageRepository.save(s);
	}

	private Stage chercherStage(Long id) {
		Stage s = stageRepository.findById(id).orElse(null);
		if (s == null)
			throw new WorkflowException("Stage introuvable");
		return s;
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
