package spring.stages.service;

import java.util.List;

import spring.stages.model.Observation;

public interface IObservationService
{
	Observation ajouterObservation(Observation o);
	void supprimerObservation(Long id);
	// retourner l'observation ayant l'id spécifié (null si elle n'existe pas)
	Observation getObservation(Long id);
	// retourner les observations et recommandations sur un stage
	List<Observation> listerObservationsParStage(Long idStage);
}
