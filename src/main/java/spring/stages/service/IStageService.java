package spring.stages.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import spring.stages.model.Stage;

public interface IStageService
{
	// valeurs possibles du statut d'un stage
	final String EN_ATTENTE = Stage.EN_ATTENTE;
	final String EN_COURS = Stage.EN_COURS;
	final String TERMINE = Stage.TERMINE;
	final String ANNULE = Stage.ANNULE;

	Stage ajouterStage(Stage s);
	Stage modifierStage(Stage s);
	void supprimerStage(Long id);

	// workflow du stage : EN_ATTENTE -> EN_COURS -> TERMINE, ou ANNULE avant la fin
	// (WorkflowException si le passage est interdit ou si une condition n'est pas remplie)
	Stage demarrerStage(Long id);
	// démarrer les stages dont la date de début est arrivée (retourne le nombre de stages démarrés)
	int demarrerStagesPrevus();
	Stage terminerStage(Long id);
	// terminer les stages dont la date de fin est passée et dont toutes les étapes sont validées
	int terminerStagesPrevus();
	// prolonger un stage en cours : la nouvelle date de fin doit être après l'ancienne
	Stage prolongerStage(Long id, Date nouvelleDateFin);
	Stage annulerStage(Long id);

	// retourner le stage ayant l'id spécifié (null s'il n'existe pas)
	Stage getStage(Long id);
	List<Stage> listerStages();
	// retourner la page numéro "page" des stages dont le sujet contient "mc"
	// et ayant le statut donné ("Tous" pour ne pas filtrer sur le statut)
	Page<Stage> chercherStages(String mc, String statut, int page, int taille);
	// retourner le stage d'un étudiant (null s'il n'a pas de stage)
	Stage getStageParEtudiant(Long idEtudiant);

	// statistiques : nombre de stages par statut (clé = statut)
	Map<String, Long> compterStagesParStatut();
	// statistiques : nombre de stages par entreprise (clé = nom de l'entreprise)
	Map<String, Long> compterStagesParEntreprise();
	// statistiques : nombre d'étudiants sans encadrant
	long compterEtudiantsSansEncadrant();

	// retourner la page des stages selon le sujet, le statut ("Tous" pour ne pas filtrer), l'entreprise
	// et la date de début comprise entre dateDu et dateAu (null pour ne pas filtrer)
	Page<Stage> filtrerStages(String mc, String statut, Long idEntreprise, Date dateDu, Date dateAu,
			int page, int taille);
}
