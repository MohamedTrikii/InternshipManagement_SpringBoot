package spring.stages.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import spring.stages.dto.EtapeStageDTO;
import spring.stages.dto.EtapeStageMapper;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.EtudiantMapper;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ObservationMapper;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.ReunionMapper;
import spring.stages.dto.StageDTO;
import spring.stages.dto.StageMapper;
import spring.stages.model.Enseignant;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// Contrôleur REST de l'espace enseignant : étudiants affectés, réunions, observations et validation des étapes
@Tag(name = "Espace Enseignant", description = "Suivi des étudiants affectés, réunions, observations et validation des étapes (#28)")
@RestController
@RequestMapping(value = "/api/enseignant/{idEnseignant}")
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

	// Lister les étudiants affectés à l'enseignant
	@Operation(summary = "Lister mes étudiants affectés", description = "Retourne la liste des étudiants encadrés par cet enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étudiants récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Enseignant introuvable")
	})
	@RequestMapping(value = "/etudiants", method = RequestMethod.GET)
	public ResponseEntity<List<EtudiantDTO>> listerMesEtudiants(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant)
	{
		Enseignant enseignant = enseignantService.getEnseignant(idEnseignant);
		if (enseignant == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EtudiantMapper.toDTOList(
				etudiantService.listerEtudiantsParEncadrant(idEnseignant)));
	}

	// Consulter le stage d'un étudiant affecté à l'enseignant
	@Operation(summary = "Consulter le stage d'un étudiant", description = "Retourne le stage d'un étudiant affecté à cet enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage récupéré avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : l'étudiant n'est pas affecté à cet enseignant"),
			@ApiResponse(responseCode = "404", description = "Enseignant, étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/etudiants/{idEtudiant}/stage", method = RequestMethod.GET)
	public ResponseEntity<StageDTO> consulterStageEtudiant(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Etudiant etudiant = etudiantService.getEtudiant(idEtudiant);
		if (etudiant == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, etudiant))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		Stage stage = stageService.getStageParEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(StageMapper.toDTO(stage));
	}

	// Lister les réunions d'un stage encadré par l'enseignant
	@Operation(summary = "Lister les réunions d'un stage", description = "Retourne les réunions de suivi d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des réunions récupérée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : ce stage n'appartient pas à un étudiant de cet enseignant"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou stage introuvable")
	})
	@RequestMapping(value = "/stages/{idStage}/reunions", method = RequestMethod.GET)
	public ResponseEntity<List<ReunionDTO>> listerReunions(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		return ResponseEntity.ok(ReunionMapper.toDTOList(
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
	@RequestMapping(value = "/stages/{idStage}/reunions", method = RequestMethod.POST)
	public ResponseEntity<ReunionDTO> ajouterReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("idStage") Long idStage,
			@Valid @RequestBody ReunionDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		Reunion r = ReunionMapper.toEntity(dto, stage);
		Reunion creee = reunionService.ajouterReunion(r);
		return ResponseEntity.status(HttpStatus.CREATED).body(ReunionMapper.toDTO(creee));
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
	public ResponseEntity<ReunionDTO> modifierReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de la réunion", example = "1") @PathVariable("idReunion") Long idReunion,
			@Valid @RequestBody ReunionDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Reunion existante = reunionService.getReunion(idReunion);
		if (existante == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		ReunionMapper.copierChamps(dto, existante, existante.getStage());
		Reunion modifiee = reunionService.modifierReunion(existante);
		return ResponseEntity.ok(ReunionMapper.toDTO(modifiee));
	}

	// Supprimer une réunion d'un stage encadré par l'enseignant
	@Operation(summary = "Supprimer une réunion", description = "Supprime une réunion de suivi d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Réunion supprimée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou réunion introuvable")
	})
	@RequestMapping(value = "/reunions/{idReunion}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimerReunion(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de la réunion", example = "1") @PathVariable("idReunion") Long idReunion)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Reunion existante = reunionService.getReunion(idReunion);
		if (existante == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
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
	@RequestMapping(value = "/stages/{idStage}/observations", method = RequestMethod.GET)
	public ResponseEntity<List<ObservationDTO>> listerObservations(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		return ResponseEntity.ok(ObservationMapper.toDTOList(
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
	@RequestMapping(value = "/stages/{idStage}/observations", method = RequestMethod.POST)
	public ResponseEntity<ObservationDTO> ajouterObservation(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("idStage") Long idStage,
			@Valid @RequestBody ObservationDTO dto)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		Observation o = ObservationMapper.toEntity(dto, stage);
		Observation creee = observationService.ajouterObservation(o);
		return ResponseEntity.status(HttpStatus.CREATED).body(ObservationMapper.toDTO(creee));
	}

	// Supprimer une observation d'un stage encadré par l'enseignant
	@Operation(summary = "Supprimer une observation", description = "Supprime une observation d'un stage encadré par l'enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Observation supprimée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou observation introuvable")
	})
	@RequestMapping(value = "/observations/{idObservation}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimerObservation(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'observation", example = "1") @PathVariable("idObservation") Long idObservation)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Observation existante = observationService.getObservation(idObservation);
		if (existante == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, existante.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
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
	@RequestMapping(value = "/stages/{idStage}/etapes", method = RequestMethod.GET)
	public ResponseEntity<List<EtapeStageDTO>> listerEtapes(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("idStage") Long idStage)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		Stage stage = stageService.getStage(idStage);
		if (stage == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		return ResponseEntity.ok(EtapeStageMapper.toDTOList(
				etapeStageService.listerEtapesParStage(idStage)));
	}

	// Valider une étape de progression déclarée par un étudiant encadré
	@Operation(summary = "Valider une étape du stage", description = "Valide une étape de progression déclarée par un étudiant encadré (validee = true, dateValidation = date du jour).")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étape validée avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé"),
			@ApiResponse(responseCode = "404", description = "Enseignant ou étape introuvable")
	})
	@RequestMapping(value = "/etapes/{idEtape}/valider", method = RequestMethod.PUT)
	public ResponseEntity<EtapeStageDTO> validerEtape(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("idEnseignant") Long idEnseignant,
			@Parameter(description = "Identifiant de l'étape", example = "1") @PathVariable("idEtape") Long idEtape)
	{
		if (enseignantService.getEnseignant(idEnseignant) == null)
			return ResponseEntity.notFound().build();
		EtapeStage etape = etapeStageService.getEtape(idEtape);
		if (etape == null)
			return ResponseEntity.notFound().build();
		if (!estEncadrant(idEnseignant, etape.getStage()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		EtapeStage validee = etapeStageService.validerEtape(idEtape);
		return ResponseEntity.ok(EtapeStageMapper.toDTO(validee));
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
