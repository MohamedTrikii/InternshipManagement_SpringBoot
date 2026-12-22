package spring.stages.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import spring.stages.dto.EnseignantDTO;
import spring.stages.dto.EnseignantMapper;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.EtudiantMapper;
import spring.stages.model.Enseignant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;

// Contrôleur REST pour la gestion des enseignants
@Tag(name = "Enseignants (Admin)", description = "Gestion des enseignants encadrants (#20)")
@RestController
@RequestMapping(value = "/api/enseignants")
public class EnseignantRestController
{
	@Autowired // injection du service enseignant
	private IEnseignantService enseignantService;

	@Autowired // injection du service étudiant pour lister les étudiants encadrés
	private IEtudiantService etudiantService;

	// Lister les enseignants (avec recherche optionnelle par mot-clé)
	@Operation(summary = "Lister les enseignants", description = "Retourne la liste des enseignants, avec recherche paginée optionnelle par mot-clé.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des enseignants récupérée avec succès")
	})
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<EnseignantDTO> lister(
			@Parameter(description = "Mot-clé de recherche sur le nom", example = "Trabelsi") @RequestParam(name = "motCle", required = false) String mc,
			@Parameter(description = "Numéro de page (commence à 0)", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
			@Parameter(description = "Taille de la page", example = "20") @RequestParam(name = "taille", defaultValue = "20") int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EnseignantMapper.toDTOList(
					enseignantService.chercherEnseignants(mc, page, taille).getContent());
		}
		return EnseignantMapper.toDTOList(enseignantService.listerEnseignants());
	}

	// Récupérer un enseignant par son identifiant
	@Operation(summary = "Récupérer un enseignant par ID", description = "Retourne les informations détaillées d'un enseignant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Enseignant trouvé"),
			@ApiResponse(responseCode = "404", description = "Enseignant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<EnseignantDTO> getParId(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("id") Long id)
	{
		Enseignant e = enseignantService.getEnseignant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EnseignantMapper.toDTO(e));
	}

	// Lister les étudiants encadrés par un enseignant
	@Operation(summary = "Lister les étudiants d'un enseignant", description = "Retourne la liste des étudiants encadrés par l'enseignant donné.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étudiants récupérée avec succès"),
			@ApiResponse(responseCode = "404", description = "Enseignant introuvable")
	})
	@RequestMapping(value = "/{id}/etudiants", method = RequestMethod.GET)
	public ResponseEntity<List<EtudiantDTO>> listerEtudiantsEncadres(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("id") Long id)
	{
		Enseignant e = enseignantService.getEnseignant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EtudiantMapper.toDTOList(etudiantService.listerEtudiantsParEncadrant(id)));
	}

	// Créer un nouvel enseignant
	@Operation(summary = "Créer un enseignant", description = "Ajoute un nouvel enseignant après validation des champs.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Enseignant créé avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides")
	})
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<EnseignantDTO> creer(@Valid @RequestBody EnseignantDTO dto)
	{
		Enseignant e = EnseignantMapper.toEntity(dto);
		Enseignant cree = enseignantService.ajouterEnseignant(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EnseignantMapper.toDTO(cree));
	}

	// Modifier un enseignant existant
	@Operation(summary = "Modifier un enseignant", description = "Met à jour les informations d'un enseignant existant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Enseignant modifié avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Enseignant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<EnseignantDTO> modifier(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("id") Long id,
			@Valid @RequestBody EnseignantDTO dto)
	{
		Enseignant existant = enseignantService.getEnseignant(id);
		if (existant == null)
			return ResponseEntity.notFound().build();
		EnseignantMapper.copierChamps(dto, existant);
		Enseignant modifie = enseignantService.modifierEnseignant(existant);
		return ResponseEntity.ok(EnseignantMapper.toDTO(modifie));
	}

	// Supprimer un enseignant
	@Operation(summary = "Supprimer un enseignant", description = "Supprime un enseignant existant.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Enseignant supprimé avec succès"),
			@ApiResponse(responseCode = "404", description = "Enseignant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimer(
			@Parameter(description = "Identifiant de l'enseignant", example = "2") @PathVariable("id") Long id)
	{
		Enseignant existant = enseignantService.getEnseignant(id);
		if (existant == null)
			return ResponseEntity.notFound().build();
		enseignantService.supprimerEnseignant(id);
		return ResponseEntity.noContent().build();
	}
}
