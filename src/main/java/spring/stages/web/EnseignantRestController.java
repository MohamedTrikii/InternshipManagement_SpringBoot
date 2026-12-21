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

import jakarta.validation.Valid;
import spring.stages.dto.EnseignantDTO;
import spring.stages.dto.EnseignantMapper;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.EtudiantMapper;
import spring.stages.model.Enseignant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;

// Contrôleur REST pour la gestion des enseignants
@RestController
@RequestMapping(value = "/api/enseignants")
public class EnseignantRestController
{
	@Autowired // injection du service enseignant
	private IEnseignantService enseignantService;

	@Autowired // injection du service étudiant pour lister les étudiants encadrés
	private IEtudiantService etudiantService;

	// Lister les enseignants (avec recherche optionnelle par mot-clé)
	@RequestMapping(value = "", method = RequestMethod.GET)
	public List<EnseignantDTO> lister(
			@RequestParam(name = "motCle", required = false) String mc,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "taille", defaultValue = "20") int taille)
	{
		if (mc != null && !mc.trim().isEmpty())
		{
			return EnseignantMapper.toDTOList(
					enseignantService.chercherEnseignants(mc, page, taille).getContent());
		}
		return EnseignantMapper.toDTOList(enseignantService.listerEnseignants());
	}

	// Récupérer un enseignant par son identifiant
	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
	public ResponseEntity<EnseignantDTO> getParId(@PathVariable("id") Long id)
	{
		Enseignant e = enseignantService.getEnseignant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EnseignantMapper.toDTO(e));
	}

	// Lister les étudiants encadrés par un enseignant
	@RequestMapping(value = "/{id}/etudiants", method = RequestMethod.GET)
	public ResponseEntity<List<EtudiantDTO>> listerEtudiantsEncadres(@PathVariable("id") Long id)
	{
		Enseignant e = enseignantService.getEnseignant(id);
		if (e == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok(EtudiantMapper.toDTOList(etudiantService.listerEtudiantsParEncadrant(id)));
	}

	// Créer un nouvel enseignant
	@RequestMapping(value = "", method = RequestMethod.POST)
	public ResponseEntity<EnseignantDTO> creer(@Valid @RequestBody EnseignantDTO dto)
	{
		Enseignant e = EnseignantMapper.toEntity(dto);
		Enseignant cree = enseignantService.ajouterEnseignant(e);
		return ResponseEntity.status(HttpStatus.CREATED).body(EnseignantMapper.toDTO(cree));
	}

	// Modifier un enseignant existant
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public ResponseEntity<EnseignantDTO> modifier(
			@PathVariable("id") Long id,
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
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<Void> supprimer(@PathVariable("id") Long id)
	{
		Enseignant existant = enseignantService.getEnseignant(id);
		if (existant == null)
			return ResponseEntity.notFound().build();
		enseignantService.supprimerEnseignant(id);
		return ResponseEntity.noContent().build();
	}
}
