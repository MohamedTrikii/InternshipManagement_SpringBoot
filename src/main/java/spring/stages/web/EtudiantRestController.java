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
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import spring.stages.dto.AffectationEncadrantDTO;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.EtudiantMapper;
import spring.stages.model.Etudiant;
import spring.stages.service.IEtudiantService;

// Contrôleur REST pour la gestion des étudiants et l'affectation d'un encadrant
@Tag(name = "Étudiants (Admin)", description = "Gestion des étudiants et affectation d'un enseignant encadrant (#20)")
@RestController
@RequestMapping(value = "/api/etudiants")
public class EtudiantRestController
{
	@Autowired // injection du service métier
	private IEtudiantService etudiantService;

	// Lister les étudiants (avec recherche optionnelle par mot-clé)
	@Operation(summary = "Lister les étudiants", description = "Retourne la liste des étudiants, avec recherche paginée optionnelle par mot-clé.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étudiants récupérée avec succès")
	})
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<EtudiantDTO> lister(
			@Parameter(description = "Mot-clé de recherche sur le nom", example = "Ben Ali") @RequestParam(name = "motCle", required = false) String mc,
			@Parameter(description = "Numéro de page (commence à 0)", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
			@Parameter(description = "Taille de la page", example = "20") @RequestParam(name = "taille", defaultValue = "20") int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EtudiantMapper.toDTOList(
					etudiantService.chercherEtudiants(mc, page, taille).getContent());
		}
		return EtudiantMapper.toDTOList(etudiantService.listerEtudiants());
	}

	// Lister les étudiants qui n'ont pas encore d'encadrant
	@Operation(summary = "Lister les étudiants sans encadrant", description = "Retourne les étudiants auxquels aucun enseignant encadrant n'est encore affecté.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étudiants sans encadrant récupérée avec succès")
	})
	@RequestMapping(value = "/sans-encadrant", method = RequestMethod.GET)
	public List<EtudiantDTO> listerSansEncadrant()
	{
		return EtudiantMapper.toDTOList(etudiantService.listerEtudiantsSansEncadrant());
	}

	// Récupérer un étudiant par son identifiant
	@Operation(summary = "Récupérer un étudiant par ID", description = "Retourne les informations détaillées d'un étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<EtudiantDTO> getParId(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id)
	{
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EtudiantMapper.toDTO(e));
	}

	// Créer un nouvel étudiant
	@Operation(summary = "Créer un étudiant", description = "Ajoute un nouvel étudiant après validation des champs.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Étudiant créé avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides")
	})
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<EtudiantDTO> creer(@Valid @RequestBody EtudiantDTO dto)
	{
		Etudiant e = EtudiantMapper.toEntity(dto);
		Etudiant cree = etudiantService.ajouterEtudiant(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EtudiantMapper.toDTO(cree));
	}

	// Modifier un étudiant existant
	@Operation(summary = "Modifier un étudiant", description = "Met à jour les informations d'un étudiant existant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étudiant modifié avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<EtudiantDTO> modifier(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id,
			@Valid @RequestBody EtudiantDTO dto)
	{
		Etudiant existant = etudiantService.getEtudiant(id);
		if (existant == null)
			return ResponseEntity.notFound().build();
		EtudiantMapper.copierChamps(dto, existant);
		Etudiant modifie = etudiantService.modifierEtudiant(existant);
		return ResponseEntity.ok(EtudiantMapper.toDTO(modifie));
	}

	// Supprimer un étudiant (refusé s'il possède un stage)
	@Operation(summary = "Supprimer un étudiant", description = "Supprime un étudiant s'il n'est rattaché à aucun stage.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Étudiant supprimé avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : l'étudiant possède un stage")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimer(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id)
	{
		Etudiant existant = etudiantService.getEtudiant(id);
		if (existant == null)
			return ResponseEntity.notFound().build();
		// un étudiant qui a un stage ne peut pas être supprimé (clé étrangère)
		if (existant.getStage() != null)
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		etudiantService.supprimerEtudiant(id);
		return ResponseEntity.noContent().build();
	}

	// Affecter un enseignant encadrant à un étudiant
	@Operation(summary = "Affecter un encadrant", description = "Associe un enseignant encadrant à un étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Encadrant affecté avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou enseignant introuvable")
	})
	@RequestMapping(value = "/{id}/encadrant", method = RequestMethod.PUT)
	public ResponseEntity<EtudiantDTO> affecterEncadrant(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id,
			@Valid @RequestBody AffectationEncadrantDTO dto)
	{
		try
		{
			Etudiant affecte = etudiantService.affecterEncadrant(id, dto.getEnseignantId());
			return ResponseEntity.ok(EtudiantMapper.toDTO(affecte));
		}
		catch (EntityNotFoundException ex)
		{
			return ResponseEntity.notFound().build();
		}
	}
}
