package spring.stages.web;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import spring.stages.controller.VerificationAcces;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.dto.EtapeStageDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.StageDTO;
import spring.stages.model.Enseignant;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// Contrôleur REST de l'espace enseignant : étudiants affectés, réunions, observations et validation des étapes
@Tag(name = "Espace Enseignant", description = "Suivi des étudiants affectés, réunions, observations et validation des étapes (#28)")
@RestController
@RequestMapping(value = "/api")
@Secured(value = {"ROLE_ENSEIGNANT"})
public class SuiviEnseignantRestController
{
	@Autowired // injection du service enseignant
	private IEnseignantService enseignantService;

	@Autowired // injection du service étudiant
	private IEtudiantService etudiantService;

	@Autowired // injection du service stage
	private IStageService stageService;

	@Autowired // injection du service réunion
	private IReunionService reunionService;

	@Autowired // injection du service observation
	private IObservationService observationService;

	@Autowired // injection du service étape de stage
	private IEtapeStageService etapeStageService;

	@Autowired // injection du service livrable
	private ILivrableService livrableService;

	// Avant chaque action : l'enseignant connecté n'agit qu'en son propre nom.
	// L'id est dans le chemin ou dans les paramètres selon l'URL (s'il manque, l'action répond 400).
	@ModelAttribute
	public void verifierAcces(Authentication auth,
			@PathVariable(name = "idEnseignant", required = false) Long idChemin,
			@RequestParam(name = "idEnseignant", required = false) Long idParametre)
	{
		Long id = idChemin != null ? idChemin : idParametre;
		if (id != null && !VerificationAcces.estConnecte(auth, "ENSEIGNANT", id))
			throw new AccessDeniedException("Accès refusé");
	}

	// Consulter le stage d'un étudiant affecté à l'enseignant
	@Operation(summary = "Consulter le stage d'un étudiant", description = "Retourne le stage d'un étudiant affecté à cet enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage récupéré avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : l'étudiant n'est pas affecté à cet enseignant"),
			@ApiResponse(responseCode = "404", description = "Enseignant, étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/enseignants/{idEnseignant}/etudiants/{idEtudiant}/stage", method = RequestMethod.GET)
	public ResponseEntity<?> consulterStageEtudiant(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Etudiant etudiant = etudiantService.getEtudiant(idEtudiant);
		if (etudiant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Étudiant introuvable", 404));
		if (!estEncadrant(idEnseignant, etudiant))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé : cet étudiant n'est pas affecté à cet enseignant", 403));
		Stage stage = stageService.getStageParEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(stage));
	}

	// Lister les réunions d'un stage encadré par l'enseignant
	@Operation(summary = "Lister les réunions d'un stage", description = "Retourne les réunions de suivi d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des réunions récupérée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : ce stage n'appartient pas à un étudiant de cet enseignant"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/reunions", method = RequestMethod.GET)
	public ResponseEntity<?> listerReunions(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @RequestParam(name = "idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(ReunionDTO.fromEntityList(
				reunionService.listerReunionsParStage(idStage)));
	}

	// Créer une réunion de suivi pour un stage encadré par l'enseignant
	@Operation(summary = "Créer une réunion de suivi", description = "Planifie ou enregistre une réunion de suivi pour un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Réunion créée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : ce stage n'appartient pas à un étudiant de cet enseignant"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/reunions", method = RequestMethod.POST)
	public ResponseEntity<?> ajouterReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Valid @RequestBody ReunionDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		if (dto.getStageId() == null)
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErreurDTO("Données invalides : le stage est obligatoire", 400));
		Stage stage = stageService.getStage(dto.getStageId());
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		Reunion r = ReunionDTO.toEntity(dto, stage);
		Reunion creee = reunionService.ajouterReunion(r);
		return ResponseEntity.status(HttpStatus.CREATED).body(ReunionDTO.fromEntity(creee));
	}

	// Modifier une réunion existante d'un stage encadré par l'enseignant
	@Operation(summary = "Modifier une réunion", description = "Met à jour une réunion de suivi d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Réunion modifiée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou réunion introuvable")
	})
	@RequestMapping(value = "/reunions/{idReunion}", method = RequestMethod.PUT)
	public ResponseEntity<?> modifierReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de la réunion", example = "1") @PathVariable("idReunion") Long idReunion,
			@Valid @RequestBody ReunionDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Reunion existante = reunionService.getReunion(idReunion);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Réunion introuvable", 404));
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		ReunionDTO.copierChamps(dto, existante, existante.getStage());
		Reunion modifiee = reunionService.modifierReunion(existante);
		return ResponseEntity.ok(ReunionDTO.fromEntity(modifiee));
	}

	// Supprimer une réunion d'un stage encadré par l'enseignant
	@Operation(summary = "Supprimer une réunion", description = "Supprime une réunion de suivi d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Réunion supprimée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou réunion introuvable")
	})
	@RequestMapping(value = "/reunions/{idReunion}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimerReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de la réunion", example = "1") @PathVariable("idReunion") Long idReunion)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Reunion existante = reunionService.getReunion(idReunion);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Réunion introuvable", 404));
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		reunionService.supprimerReunion(idReunion);
		return ResponseEntity.noContent().build();
	}

	// Lister les observations d'un stage encadré par l'enseignant
	@Operation(summary = "Lister les observations d'un stage", description = "Retourne les observations et recommandations d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des observations récupérée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/observations", method = RequestMethod.GET)
	public ResponseEntity<?> listerObservations(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @RequestParam(name = "idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(ObservationDTO.fromEntityList(
				observationService.listerObservationsParStage(idStage)));
	}

	// Ajouter une observation et une recommandation sur un stage encadré par l'enseignant
	@Operation(summary = "Ajouter une observation", description = "Ajoute une observation et une recommandation sur un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Observation ajoutée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/observations", method = RequestMethod.POST)
	public ResponseEntity<?> ajouterObservation(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Valid @RequestBody ObservationDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		if (dto.getStageId() == null)
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErreurDTO("Données invalides : le stage est obligatoire", 400));
		Stage stage = stageService.getStage(dto.getStageId());
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		Observation o = ObservationDTO.toEntity(dto, stage);
		Observation creee = observationService.ajouterObservation(o);
		return ResponseEntity.status(HttpStatus.CREATED).body(ObservationDTO.fromEntity(creee));
	}

	// Supprimer une observation d'un stage encadré par l'enseignant
	@Operation(summary = "Supprimer une observation", description = "Supprime une observation d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Observation supprimée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou observation introuvable")
	})
	@RequestMapping(value = "/observations/{idObservation}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimerObservation(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'observation", example = "1") @PathVariable("idObservation") Long idObservation)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Observation existante = observationService.getObservation(idObservation);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Observation introuvable", 404));
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		observationService.supprimerObservation(idObservation);
		return ResponseEntity.noContent().build();
	}

	// Lister les étapes d'un stage encadré par l'enseignant
	@Operation(summary = "Lister les étapes d'un stage", description = "Retourne les étapes d'avancement déclarées pour un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étapes récupérée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/etapes", method = RequestMethod.GET)
	public ResponseEntity<?> listerEtapes(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @RequestParam(name = "idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(EtapeStageDTO.fromEntityList(
				etapeStageService.listerEtapesParStage(idStage)));
	}

	// Lister les livrables d'un stage encadré par l'enseignant (l'étudiant les dépose, l'enseignant les consulte)
	@Operation(summary = "Lister les livrables d'un stage", description = "Retourne les livrables déposés pour un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des livrables récupérée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/livrables", method = RequestMethod.GET)
	public ResponseEntity<?> listerLivrables(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @RequestParam(name = "idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(LivrableDTO.fromEntityList(
				livrableService.listerLivrablesParStage(idStage)));
	}

	// Valider une étape de progression déclarée par un étudiant encadré
	@Operation(summary = "Valider une étape du stage", description = "Valide une étape de progression déclarée par un étudiant encadré (validee = true, dateValidation = date du jour).")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étape validée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou étape introuvable")
	})
	@RequestMapping(value = "/etapes/{idEtape}/validation", method = RequestMethod.PUT)
	public ResponseEntity<?> validerEtape(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'étape", example = "1") @PathVariable("idEtape") Long idEtape)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		EtapeStage etape = etapeStageService.getEtape(idEtape);
		if (etape == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Étape introuvable", 404));
		if (!estEncadrant(idEnseignant, etape.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		EtapeStage validee = etapeStageService.validerEtape(idEtape);
		return ResponseEntity.ok(EtapeStageDTO.fromEntity(validee));
	}

	// Démarrer un stage encadré par l'enseignant, sans attendre sa date de début (EN_ATTENTE -> EN_COURS)
	@Operation(summary = "Démarrer un stage", description = "Passe un stage de EN_ATTENTE à EN_COURS, sans attendre sa date de début.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage démarré"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Action refusée par le workflow")
	})
	@RequestMapping(value = "/stages/{idStage}/demarrer", method = RequestMethod.PUT)
	public ResponseEntity<?> demarrerStage(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "1") @PathVariable("idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(StageDTO.fromEntity(stageService.demarrerStage(idStage)));
	}

	// Prolonger un stage encadré par l'enseignant (nouvelle date de fin)
	@Operation(summary = "Prolonger un stage", description = "Donne une nouvelle date de fin, après la date actuelle, à un stage en cours.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage prolongé"),
			@ApiResponse(responseCode = "400", description = "Date manquante ou invalide"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Action refusée par le workflow")
	})
	@RequestMapping(value = "/stages/{idStage}/prolonger", method = RequestMethod.PUT)
	public ResponseEntity<?> prolongerStage(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "1") @PathVariable("idStage") Long idStage,
			@Parameter(description = "Nouvelle date de fin", example = "2027-03-31") @RequestParam(name = "dateFin") @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(StageDTO.fromEntity(stageService.prolongerStage(idStage, dateFin)));
	}

	// Terminer un stage encadré par l'enseignant (EN_COURS -> TERMINE)
	@Operation(summary = "Terminer un stage", description = "Passe un stage de EN_COURS à TERMINE. Toutes ses étapes doivent être validées.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage terminé"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Action refusée par le workflow")
	})
	@RequestMapping(value = "/stages/{idStage}/terminer", method = RequestMethod.PUT)
	public ResponseEntity<?> terminerStage(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @RequestParam(name = "idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "1") @PathVariable("idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Enseignant introuvable", 404));
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Stage introuvable", 404));
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé", 403));
		return ResponseEntity.ok(StageDTO.fromEntity(stageService.terminerStage(idStage)));
	}

	// Vérifier que l'enseignant est bien l'encadrant de l'étudiant
	private boolean estEncadrant(Long idEnseignant, Etudiant etudiant)
	{
		if (idEnseignant == null || etudiant == null || etudiant.getEncadrant() == null)
			return false;
		return idEnseignant.equals(etudiant.getEncadrant().getId());
	}

	// Vérifier que l'enseignant est bien l'encadrant de l'étudiant du stage
	private boolean estEncadrant(Long idEnseignant, Stage stage)
	{
		return stage != null && estEncadrant(idEnseignant, stage.getEtudiant());
	}
}
