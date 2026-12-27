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
import spring.stages.dto.ApiErreurDTO;
import spring.stages.dto.EntrepriseDTO;
import spring.stages.model.Entreprise;
import spring.stages.service.IEntrepriseService;

// Contrôleur REST pour la gestion des entreprises d'accueil
@Tag(name = "Entreprises (Admin)", description = "Gestion des entreprises d'accueil (#21)")
@RestController
@RequestMapping(value = "/api/entreprises")
@Secured(value = {"ROLE_ADMIN"})
public class EntrepriseRestController
{
	@Autowired // injection du service entreprise
	private IEntrepriseService entrepriseService;

	// Lister les entreprises (avec recherche optionnelle par mot-clé)
	@Operation(summary = "Lister les entreprises", description = "Retourne la liste des entreprises d'accueil, avec recherche paginée optionnelle par mot-clé.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des entreprises récupérée avec succès")
	})
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<EntrepriseDTO> lister(
			@Parameter(description = "Mot-clé de recherche sur le nom", example = "Vermeg") @RequestParam(name = "motCle", required = false) String mc,
			@Parameter(description = "Numéro de page (commence à 0)", example = "0") @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
			@Parameter(description = "Taille de la page", example = "20") @RequestParam(name = "taille", defaultValue = "20") @Min(1) int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EntrepriseDTO.fromEntityList(
					entrepriseService.chercherEntreprises(mc, page, taille).getContent());
		}
		return EntrepriseDTO.fromEntityList(entrepriseService.listerEntreprises());
	}

	// Récupérer une entreprise par son identifiant
	@Operation(summary = "Récupérer une entreprise par ID", description = "Retourne les détails d'une entreprise d'accueil.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Entreprise trouvée"),
			@ApiResponse(responseCode = "404", description = "Entreprise introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<?> getParId(
			@Parameter(description = "Identifiant de l'entreprise", example = "1") @PathVariable("id") Long id)
	{
		Entreprise e = entrepriseService.getEntreprise(id);
		if (e == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Entreprise introuvable", 404));
		return ResponseEntity.ok(EntrepriseDTO.fromEntity(e));
	}

	// Créer une nouvelle entreprise
	@Operation(summary = "Créer une entreprise", description = "Ajoute une nouvelle entreprise d'accueil après validation.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Entreprise créée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides")
	})
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<EntrepriseDTO> creer(@Valid @RequestBody EntrepriseDTO dto)
	{
		Entreprise e = EntrepriseDTO.toEntity(dto);
		Entreprise cree = entrepriseService.ajouterEntreprise(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EntrepriseDTO.fromEntity(cree));
	}

	// Modifier une entreprise existante
	@Operation(summary = "Modifier une entreprise", description = "Met à jour les informations d'une entreprise existante.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Entreprise modifiée avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Entreprise introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<?> modifier(
			@Parameter(description = "Identifiant de l'entreprise", example = "1") @PathVariable("id") Long id,
			@Valid @RequestBody EntrepriseDTO dto)
	{
		Entreprise existante = entrepriseService.getEntreprise(id);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Entreprise introuvable", 404));
		EntrepriseDTO.copierChamps(dto, existante);
		Entreprise modifiee = entrepriseService.modifierEntreprise(existante);
		return ResponseEntity.ok(EntrepriseDTO.fromEntity(modifiee));
	}

	// Supprimer une entreprise (refusé si elle accueille des stages)
	@Operation(summary = "Supprimer une entreprise", description = "Supprime une entreprise si elle n'accueille aucun stage.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Entreprise supprimée avec succès"),
			@ApiResponse(responseCode = "404", description = "Entreprise introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : l'entreprise accueille des stages")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimer(
			@Parameter(description = "Identifiant de l'entreprise", example = "1") @PathVariable("id") Long id)
	{
		Entreprise existante = entrepriseService.getEntreprise(id);
		if (existante == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErreurDTO("Entreprise introuvable", 404));
		// une entreprise qui accueille des stages ne peut pas être supprimée
		if (existante.getStages() != null && !existante.getStages().isEmpty())
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("L'entreprise accueille déjà des stages", 409));
		entrepriseService.supprimerEntreprise(id);
		return ResponseEntity.noContent().build();
	}
}
