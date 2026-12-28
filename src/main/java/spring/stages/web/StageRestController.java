package spring.stages.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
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
import jakarta.validation.constraints.Min;
import spring.stages.dto.StageDTO;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

// Contrôleur REST pour la gestion des stages
@Tag(name = "Stages (Admin)", description = "Gestion des stages des étudiants (#21)")
@RestController
@RequestMapping(value = "/api/stages")
@Secured(value = {"ROLE_ADMIN"})
public class StageRestController
{
	@Autowired // injection du service stage
	private IStageService stageService;

	@Autowired // injection du service étudiant
	private IEtudiantService etudiantService;

	@Autowired // injection du service entreprise
	private IEntrepriseService entrepriseService;

	// Lister les stages (avec filtrage optionnel par mot-clé et statut)
	@Operation(summary = "Lister les stages", description = "Retourne la liste des stages, avec filtrage optionnel par mot-clé et statut.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des stages récupérée avec succès")
	})
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<StageDTO> lister(
			@Parameter(description = "Mot-clé de recherche sur le sujet", example = "Spring Boot") @RequestParam(name = "motCle", required = false) String mc,
			@Parameter(description = "Filtre sur le statut (Tous, EN_ATTENTE, EN_COURS, TERMINE, ANNULE)", example = "EN_COURS") @RequestParam(name = "statut", defaultValue = "Tous") String statut,
			@Parameter(description = "Numéro de page (commence à 0)", example = "0") @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
			@Parameter(description = "Taille de la page", example = "20") @RequestParam(name = "taille", defaultValue = "20") @Min(1) int taille)
	{
		if ((mc != null && !mc.trim().isEmpty()) || !"Tous".equals(statut))
		{
			return StageDTO.fromEntityList(
					stageService.chercherStages(mc == null ? "" : mc, statut, page, taille).getContent());
		}
		return StageDTO.fromEntityList(stageService.listerStages());
	}

	// Récupérer un stage par son identifiant
	@Operation(summary = "Récupérer un stage par ID", description = "Retourne les détails d'un stage.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage trouvé"),
			@ApiResponse(responseCode = "404", description = "Stage introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<?> getParId(
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("id") Long id)
	{
		Stage s = stageService.getStage(id);
		if (s == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(s));
	}

	// Récupérer le stage d'un étudiant
	@Operation(summary = "Récupérer le stage d'un étudiant", description = "Retourne le stage associé à l'identifiant d'un étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage trouvé"),
			@ApiResponse(responseCode = "404", description = "Stage introuvable pour cet étudiant")
	})
	@RequestMapping(value = "/etudiant/{idEtudiant}", method = RequestMethod.GET)
	public ResponseEntity<?> getParEtudiant(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("idEtudiant") Long idEtudiant)
	{
		Stage s = stageService.getStageParEtudiant(idEtudiant);
		if (s == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(s));
	}

	// Créer un nouveau stage
	@Operation(summary = "Créer un stage", description = "Crée un nouveau stage pour un étudiant et une entreprise existants.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Stage créé avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou entreprise introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : l'étudiant possède déjà un stage")
	})
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<?> creer(@Valid @RequestBody StageDTO dto)
	{
		Etudiant etudiant = etudiantService.getEtudiant(dto.getEtudiantId());
		Entreprise entreprise = entrepriseService.getEntreprise(dto.getEntrepriseId());
		if (etudiant == null || entreprise == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou entreprise introuvable", 404));
		if (dto.getDateFin().before(dto.getDateDebut()))
			return datesInvalides();
		// un étudiant ne peut avoir qu'un seul stage (relation @OneToOne)
		if (stageService.getStageParEtudiant(etudiant.getId()) != null)
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("L'étudiant possède déjà un stage", 409));

		Stage s = StageDTO.toEntity(dto, etudiant, entreprise);
		Stage cree = stageService.ajouterStage(s);
		return ResponseEntity.status(HttpStatus.CREATED).body(StageDTO.fromEntity(cree));
	}

	// Modifier un stage existant
	@Operation(summary = "Modifier un stage", description = "Met à jour un stage existant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage modifié avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Stage, étudiant ou entreprise introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : l'étudiant possède déjà un autre stage")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<?> modifier(
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("id") Long id,
			@Valid @RequestBody StageDTO dto)
	{
		Stage existant = stageService.getStage(id);
		if (existant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		Etudiant etudiant = etudiantService.getEtudiant(dto.getEtudiantId());
		Entreprise entreprise = entrepriseService.getEntreprise(dto.getEntrepriseId());
		if (etudiant == null || entreprise == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou entreprise introuvable", 404));

		if (dto.getDateFin().before(dto.getDateDebut()))
			return datesInvalides();
		// l'étudiant choisi ne doit pas avoir un autre stage
		Stage autre = stageService.getStageParEtudiant(etudiant.getId());
		if (autre != null && !autre.getId().equals(id))
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("L'étudiant possède déjà un stage", 409));

		StageDTO.copierChamps(dto, existant, etudiant, entreprise);
		Stage modifie = stageService.modifierStage(existant);
		return ResponseEntity.ok(StageDTO.fromEntity(modifie));
	}

	// Démarrer un stage (EN_ATTENTE -> EN_COURS)
	@Operation(summary = "Démarrer un stage", description = "Passe un stage de EN_ATTENTE à EN_COURS. L'étudiant et son encadrant doivent être affectés.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage démarré"),
			@ApiResponse(responseCode = "404", description = "Stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Action refusée par le workflow")
	})
	@RequestMapping(value = "/{id}/demarrer", method = RequestMethod.PUT)
	public ResponseEntity<?> demarrer(
			@Parameter(description = "Identifiant du stage", example = "4") @PathVariable("id") Long id)
	{
		if (stageService.getStage(id) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(stageService.demarrerStage(id)));
	}

	// Annuler un stage (EN_ATTENTE ou EN_COURS -> ANNULE)
	@Operation(summary = "Annuler un stage", description = "Annule un stage en attente ou en cours. Cet état est final.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Stage annulé"),
			@ApiResponse(responseCode = "404", description = "Stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Action refusée par le workflow")
	})
	@RequestMapping(value = "/{id}/annuler", method = RequestMethod.PUT)
	public ResponseEntity<?> annuler(
			@Parameter(description = "Identifiant du stage", example = "4") @PathVariable("id") Long id)
	{
		if (stageService.getStage(id) == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		return ResponseEntity.ok(StageDTO.fromEntity(stageService.annulerStage(id)));
	}

	// Supprimer un stage (refusé s'il possède déjà un suivi)
	@Operation(summary = "Supprimer un stage", description = "Supprime un stage s'il ne contient aucun élément de suivi.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Stage supprimé avec succès"),
			@ApiResponse(responseCode = "404", description = "Stage introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : le stage possède déjà un suivi")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimer(
			@Parameter(description = "Identifiant du stage", example = "10") @PathVariable("id") Long id)
	{
		Stage existant = stageService.getStage(id);
		if (existant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Stage introuvable", 404));
		// un stage qui a déjà un suivi (réunions, observations, étapes, livrables) n'est pas supprimé
		if (aUnSuivi(existant))
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("Le stage possède déjà un suivi", 409));
		stageService.supprimerStage(id);
		return ResponseEntity.noContent().build();
	}

	// Vérifier si le stage contient déjà des éléments de suivi
	private boolean aUnSuivi(Stage s)
	{
		return (s.getReunions() != null && !s.getReunions().isEmpty())
				|| (s.getObservations() != null && !s.getObservations().isEmpty())
				|| (s.getEtapes() != null && !s.getEtapes().isEmpty())
				|| (s.getLivrables() != null && !s.getLivrables().isEmpty());
	}

	// Réponse 400 : la date de fin précède la date de début
	private ResponseEntity<?> datesInvalides()
	{
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErreurDTO("La date de fin doit être après la date de début", 400));
	}
}
