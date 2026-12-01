package spring.stages.service;

import java.util.List;

import spring.stages.model.EtapeStage;

public interface IEtapeStageService
{
	// déclarer l'avancement d'une étape (création ou mise à jour) par l'étudiant
	EtapeStage declarerAvancement(EtapeStage etape);
	// valider une étape par l'enseignant encadrant (validee = true, dateValidation = date du jour)
	EtapeStage validerEtape(Long idEtape);
	// retourner l'étape ayant l'id spécifié (null si elle n'existe pas)
	EtapeStage getEtape(Long id);
	// retourner les étapes de progression d'un stage
	List<EtapeStage> listerEtapesParStage(Long idStage);
}
