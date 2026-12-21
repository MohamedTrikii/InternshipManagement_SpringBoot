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

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import spring.stages.dto.AffectationEncadrantDTO;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.EtudiantMapper;
import spring.stages.model.Etudiant;
import spring.stages.service.IEtudiantService;

// Contrôleur REST pour la gestion des étudiants et l'affectation d'un encadrant
@RestController
@RequestMapping(value = "/api/etudiants")
public class EtudiantRestController
{
	@Autowired // injection du service métier
	private IEtudiantService etudiantService;

	// Lister les étudiants (avec recherche optionnelle par mot-clé)
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<EtudiantDTO> lister(
			@RequestParam(name = "motCle", required = false) String mc,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "taille", defaultValue = "20") int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EtudiantMapper.toDTOList(
					etudiantService.chercherEtudiants(mc, page, taille).getContent());
		}
		return EtudiantMapper.toDTOList(etudiantService.listerEtudiants());
	}

	// Lister les étudiants qui n'ont pas encore d'encadrant
	@RequestMapping(value = "/sans-encadrant", method = RequestMethod.GET)
	public List<EtudiantDTO> listerSansEncadrant()
	{
		return EtudiantMapper.toDTOList(etudiantService.listerEtudiantsSansEncadrant());
	}

	// Récupérer un étudiant par son identifiant
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<EtudiantDTO> getParId(@PathVariable("id") Long id)
	{
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EtudiantMapper.toDTO(e));
	}

	// Créer un nouvel étudiant
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<EtudiantDTO> creer(@Valid @RequestBody EtudiantDTO dto)
	{
		Etudiant e = EtudiantMapper.toEntity(dto);
		Etudiant cree = etudiantService.ajouterEtudiant(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EtudiantMapper.toDTO(cree));
	}

	// Modifier un étudiant existant
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<EtudiantDTO> modifier(
			@PathVariable("id") Long id,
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
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimer(@PathVariable("id") Long id)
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
	@RequestMapping(value = "/{id}/encadrant", method = RequestMethod.PUT)
	public ResponseEntity<EtudiantDTO> affecterEncadrant(
			@PathVariable("id") Long id,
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
