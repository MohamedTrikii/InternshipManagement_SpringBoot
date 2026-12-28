package spring.stages.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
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
import jakarta.validation.constraints.Min;
import spring.stages.controller.VerificationAcces;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.model.Etudiant;
import spring.stages.service.IEtudiantService;

// Contrôleur REST pour la gestion des étudiants et l'affectation d'un encadrant
@Tag(name = "Étudiants (Admin)", description = "Gestion des étudiants et affectation d'un enseignant encadrant (#20)")
@RestController
@RequestMapping(value = "/api/etudiants")
@Secured(value = {"ROLE_ADMIN"})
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
			@Parameter(description = "Numéro de page (commence à 0)", example = "0") @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
			@Parameter(description = "Taille de la page", example = "20") @RequestParam(name = "taille", defaultValue = "20") @Min(1) int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EtudiantDTO.fromEntityList(
					etudiantService.chercherEtudiants(mc, page, taille).getContent());
		}
		return EtudiantDTO.fromEntityList(etudiantService.listerEtudiants());
	}

	// Lister les étudiants qui n'ont pas encore d'encadrant
	@Operation(summary = "Lister les étudiants sans encadrant", description = "Retourne les étudiants auxquels aucun enseignant encadrant n'est encore affecté.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Liste des étudiants sans encadrant récupérée avec succès")
	})
	@RequestMapping(value = "/sans-encadrant", method = RequestMethod.GET)
	public List<EtudiantDTO> listerSansEncadrant()
	{
		return EtudiantDTO.fromEntityList(etudiantService.listerEtudiantsSansEncadrant());
	}

	// Récupérer un étudiant par son identifiant
	@Operation(summary = "Récupérer un étudiant par ID", description = "Retourne les informations détaillées d'un étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable")
	})
	@Secured(value = {"ROLE_ADMIN", "ROLE_ETUDIANT"})
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<?> getParId(Authentication auth,
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id)
	{
		// un étudiant ne consulte que sa propre fiche
		if (VerificationAcces.aLeRole(auth, "ETUDIANT")
				&& !VerificationAcces.estConnecte(auth, "ETUDIANT", id))
			throw new AccessDeniedException("Accès refusé");
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant introuvable", 404));
		return ResponseEntity.ok(EtudiantDTO.fromEntity(e));
	}

	// Créer un nouvel étudiant
	@Operation(summary = "Créer un étudiant", description = "Ajoute un nouvel étudiant après validation des champs.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Étudiant créé avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides")
	})
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<?> creer(@Valid @RequestBody EtudiantDTO dto)
	{
		if (etudiantService.matriculeExiste(dto.getMatricule()))
			return matriculeUtilise();
		Etudiant e = EtudiantDTO.toEntity(dto);
		Etudiant cree = etudiantService.ajouterEtudiant(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EtudiantDTO.fromEntity(cree));
	}

	// Modifier un étudiant existant
	@Operation(summary = "Modifier un étudiant", description = "Met à jour les informations d'un étudiant existant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Étudiant modifié avec succès"),
			@ApiResponse(responseCode = "400", description = "Données invalides"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<?> modifier(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id,
			@Valid @RequestBody EtudiantDTO dto)
	{
		Etudiant existant = etudiantService.getEtudiant(id);
		if (existant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant introuvable", 404));
		if (!dto.getMatricule().equals(existant.getMatricule()) && etudiantService.matriculeExiste(dto.getMatricule()))
			return matriculeUtilise();
		EtudiantDTO.copierChamps(dto, existant);
		Etudiant modifie = etudiantService.modifierEtudiant(existant);
		return ResponseEntity.ok(EtudiantDTO.fromEntity(modifie));
	}

	// Supprimer un étudiant (refusé s'il possède un stage)
	@Operation(summary = "Supprimer un étudiant", description = "Supprime un étudiant s'il n'est rattaché à aucun stage.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Étudiant supprimé avec succès"),
			@ApiResponse(responseCode = "404", description = "Étudiant introuvable"),
			@ApiResponse(responseCode = "409", description = "Conflit : l'étudiant possède un stage")
	})
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<?> supprimer(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id)
	{
		Etudiant existant = etudiantService.getEtudiant(id);
		if (existant == null)
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant introuvable", 404));
		// un étudiant qui a un stage ne peut pas être supprimé (clé étrangère)
		if (existant.getStage() != null)
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("L'étudiant possède déjà un stage", 409));
		etudiantService.supprimerEtudiant(id);
		return ResponseEntity.noContent().build();
	}

	// Affecter un enseignant encadrant à un étudiant
	@Operation(summary = "Affecter un encadrant", description = "Associe un enseignant encadrant à un étudiant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Encadrant affecté avec succès"),
			@ApiResponse(responseCode = "400", description = "Identifiant invalide"),
			@ApiResponse(responseCode = "404", description = "Étudiant ou enseignant introuvable")
	})
	@RequestMapping(value = "/{id}/encadrant/{idEns}", method = RequestMethod.PUT)
	public ResponseEntity<?> affecterEncadrant(
			@Parameter(description = "Identifiant de l'étudiant", example = "1") @PathVariable("id") Long id,
			@Parameter(description = "Identifiant de l'enseignant encadrant", example = "2") @PathVariable("idEns") Long idEns)
	{
		try
		{
			Etudiant affecte = etudiantService.affecterEncadrant(id, idEns);
			return ResponseEntity.ok(EtudiantDTO.fromEntity(affecte));
		}
		catch (EntityNotFoundException ex)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiErreurDTO("Étudiant ou enseignant introuvable", 404));
		}
	}

	// Réponse 409 : le matricule est celui d'un autre étudiant
	private ResponseEntity<?> matriculeUtilise()
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErreurDTO("Ce matricule est déjà utilisé", 409));
	}
}
