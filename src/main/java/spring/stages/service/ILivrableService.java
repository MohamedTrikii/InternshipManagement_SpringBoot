package spring.stages.service;

import java.util.List;

import spring.stages.model.Livrable;

public interface ILivrableService
{
	// déposer les informations ou le lien d'un livrable
	Livrable deposerLivrable(Livrable l);
	void supprimerLivrable(Long id);
	// retourner le livrable ayant l'id spécifié (null s'il n'existe pas)
	Livrable getLivrable(Long id);
	// retourner les livrables déposés pour un stage
	List<Livrable> listerLivrablesParStage(Long idStage);
}
