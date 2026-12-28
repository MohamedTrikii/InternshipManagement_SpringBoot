package spring.stages.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import spring.stages.controller.VerificationAcces;
import spring.stages.dto.EtapeStageDTO;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.StageDTO;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Stage;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// Contrôleur REST de l'espace étudiant : consultation du stage, avancement, livrables, réunions et observations
@Tag(name = "Espace Étudiant", description = "Consultation du stage, déclaration d'avancement, dépôt de livrables, lecture des réunions et des observations (#30)")
@RestController
@RequestMapping(value = "/api/etudiants/{idEtudiant}")
@Secured(value = {"ROLE_ETUDIANT"})
public class EspaceEtudiantRestController
{
	@Autowired // injection du service étudiant
	private IEtudiantService etudiantService;

	@Autowired // injection du service stage
	private IStageService stageService;

	@Autowired // injection du service étape de stage
	private IEtapeStageService etapeStageService;

	@Autowired // injection du service livrable
	private ILivrableService livrableService;

	@Autowired // injection du service observation
	private IObservationService observationService;

	@Autowired // injection du service réunion
	private IReunionService reunionService;

	// Avant chaque action : l'étudiant connecté n'accède qu'à ses propres données
	@ModelAttribute
	public void verifierAcces(Authentication auth, @PathVariable("idEtudiant") Long idEtudiant)
	{
		if (!VerificationAcces.estConnecte(auth, "ETUDIANT", idEtudiant))
			throw new AccessDeniedException("Accès refusé");
	}

	// Consulter son propre stage
	@Operation(summary = "Consulter son stage", description = "Retourne les informations du stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage récupéré avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/stage", method = RequestMethod.GET)
	public ResponseEntity<?> consulterMonStage(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(stage));
	}

	// Consulter ses étapes d'avancement
	@Operation(summary = "Lister ses étapes d'avancement", description = "Retourne les étapes de progression du stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étapes récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/etapes", method = RequestMethod.GET)
	public ResponseEntity<?> listerMesEtapes(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		return ResponseEntity.ok(EtapeStageDTO.fromEntityList(
				etapeStageService.listerEtapesParStage(stage.getId())));
	}

	// Déclarer une nouvelle étape d'avancement sur son stage
	@Operation(summary = "Déclarer une étape d'avancement", description = "Déclare une nouvelle étape d'avancement sur le stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Étape déclarée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/etapes", method = RequestMethod.POST)
	public ResponseEntity<?> declarerAvancement(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant,
			@Valid @RequestBody EtapeStageDTO dto)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		EtapeStage etape = EtapeStageDTO.toEntity(dto, stage);
		EtapeStage enregistree = etapeStageService.declarerAvancement(etape);
		return ResponseEntity.status(HttpStatus.CREATED).body(EtapeStageDTO.fromEntity(enregistree));
	}

	// Mettre à jour l'avancement d'une étape appartenant à son stage
	@Operation(summary = "Modifier l'avancement d'une étape", description = "Met à jour l'avancement d'une étape appartenant au stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Avancement mis à jour avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : cette étape appartient à un autre étudiant"),
			@ApiResponse(responseCode = "404", description = "Étudiant, stage ou étape introuvable")
	})
	@RequestMapping(value = "/etapes/{idEtape}", method = RequestMethod.PUT)
	public ResponseEntity<?> modifierAvancement(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant,
			@Parameter(description = "Identifiant de l'étape", example = "1") @PathVariable("idEtape") Long idEtape,
			@Valid @RequestBody EtapeStageDTO dto)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		EtapeStage existante = etapeStageService.getEtape(idEtape);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étape introuvable", 404));
		// un étudiant ne peut modifier que ses propres étapes
		if (!appartientAuStage(existante.getStage(), stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé : cette étape appartient à un autre étudiant", 403));
		EtapeStageDTO.copierChampsDeclaration(dto, existante);
		EtapeStage modifiee = etapeStageService.declarerAvancement(existante);
		return ResponseEntity.ok(EtapeStageDTO.fromEntity(modifiee));
	}

	// Lister les livrables déposés pour son stage
	@Operation(summary = "Lister ses livrables", description = "Retourne les livrables déposés par l'étudiant pour son stage.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des livrables récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/livrables", method = RequestMethod.GET)
	public ResponseEntity<?> listerMesLivrables(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		return ResponseEntity.ok(LivrableDTO.fromEntityList(
				livrableService.listerLivrablesParStage(stage.getId())));
	}

	// Déposer les informations ou le lien d'un livrable pour son stage
	@Operation(summary = "Déposer un livrable", description = "Dépose les informations ou le lien d'un livrable pour le stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Livrable déposé avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/livrables", method = RequestMethod.POST)
	public ResponseEntity<?> deposerLivrable(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant,
			@Valid @RequestBody LivrableDTO dto)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		Livrable livrable = LivrableDTO.toEntity(dto, stage);
		Livrable depose = livrableService.deposerLivrable(livrable);
		return ResponseEntity.status(HttpStatus.CREATED).body(LivrableDTO.fromEntity(depose));
	}

	// Supprimer un livrable déposé sur son propre stage
	@Operation(summary = "Supprimer un livrable", description = "Supprime un livrable appartenant au stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Livrable supprimé avec succès"),
			@ApiResponse(responseCode = "403", description = "Accès refusé : ce livrable appartient à un autre étudiant"),
			@ApiResponse(responseCode = "404", description = "Étudiant, stage ou livrable introuvable")
	})
	@RequestMapping(value = "/livrables/{idLivrable}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimerLivrable(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant,
			@Parameter(description = "Identifiant du livrable", example = "1") @PathVariable("idLivrable") Long idLivrable)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		Livrable existant = livrableService.getLivrable(idLivrable);
		if (existant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Livrable introuvable", 404));
		// un étudiant ne peut supprimer que ses propres livrables
		if (!appartientAuStage(existant.getStage(), stage))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErreurDTO("Accès refusé : ce livrable appartient à un autre étudiant", 403));
		livrableService.supprimerLivrable(idLivrable);
		return ResponseEntity.noContent().build();
	}

	// Lire les observations et recommandations de l'enseignant sur son stage
	@Operation(summary = "Lire les observations de l'encadrant", description = "Retourne les observations et recommandations formulées sur le stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des observations récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/observations", method = RequestMethod.GET)
	public ResponseEntity<?> lireMesObservations(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		return ResponseEntity.ok(ObservationDTO.fromEntityList(
				observationService.listerObservationsParStage(stage.getId())));
	}

	// Lire les réunions de suivi de son stage (l'encadrant les gère, l'étudiant les consulte)
	@Operation(summary = "Lire les réunions de suivi", description = "Retourne la date, le sujet et le compte rendu des réunions du stage de l'étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des réunions récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou stage introuvable")
	})
	@RequestMapping(value = "/reunions", method = RequestMethod.GET)
	public ResponseEntity<?> lireMesReunions(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage stage = getStageEtudiant(idEtudiant);
		if (stage == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou stage introuvable", 404));
		return ResponseEntity.ok(ReunionDTO.fromEntityList(
				reunionService.listerReunionsParStage(stage.getId())));
	}

	// Récupérer le stage de l'étudiant s'il existe
	private Stage getStageEtudiant(Long idEtudiant)
	{
		Etudiant etudiant = etudiantService.getEtudiant(idEtudiant);
		if (etudiant == null)
			return null;
		return stageService.getStageParEtudiant(idEtudiant);
	}

	// Vérifier qu'une ressource appartient bien au stage de l'étudiant
	private boolean appartientAuStage(Stage stageRessource, Stage stageEtudiant)
	{
		return stageRessource != null
				&& stageEtudiant != null
				&& stageEtudiant.getId().equals(stageRessource.getId());
	}
}
