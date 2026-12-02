package spring.stages.service;

import java.util.List;

import spring.stages.model.Reunion;

public interface IReunionService
{
	Reunion ajouterReunion(Reunion r);
	Reunion modifierReunion(Reunion r);
	void supprimerReunion(Long id);
	// retourner la réunion ayant l'id spécifié (null si elle n'existe pas)
	Reunion getReunion(Long id);
	// retourner les réunions de suivi d'un stage
	List<Reunion> listerReunionsParStage(Long idStage);
}
