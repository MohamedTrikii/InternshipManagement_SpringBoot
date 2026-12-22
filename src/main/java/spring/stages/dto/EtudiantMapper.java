package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.Etudiant;

// Mapper manuel entre l'entité Etudiant et EtudiantDTO
public class EtudiantMapper
{
	// Convertir une entité Etudiant en EtudiantDTO
	public static EtudiantDTO toDTO(Etudiant e)
	{
		if (e == null)
			return null;
		EtudiantDTO dto = new EtudiantDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setPrenom(e.getPrenom());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		dto.setMatricule(e.getMatricule());
		dto.setNiveau(e.getNiveau());
		if (e.getEncadrant() != null)
		{
			dto.setEncadrantId(e.getEncadrant().getId());
			dto.setEncadrantNom(e.getEncadrant().getPrenom() + " " + e.getEncadrant().getNom());
		}
		if (e.getStage() != null)
		{
			dto.setStageId(e.getStage().getId());
		}
		return dto;
	}

	// Convertir une liste d'entités Etudiant en liste de EtudiantDTO
	public static List<EtudiantDTO> toDTOList(List<Etudiant> etudiants)
	{
		List<EtudiantDTO> dtos = new ArrayList<EtudiantDTO>();
		if (etudiants == null)
			return dtos;
		for (Etudiant e : etudiants)
		{
			dtos.add(toDTO(e));
		}
		return dtos;
	}

	// Convertir un EtudiantDTO en nouvelle entité Etudiant
	public static Etudiant toEntity(EtudiantDTO dto)
	{
		if (dto == null)
			return null;
		Etudiant e = new Etudiant();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EtudiantDTO dto, Etudiant e)
	{
		e.setNom(dto.getNom());
		e.setPrenom(dto.getPrenom());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
		e.setMatricule(dto.getMatricule());
		e.setNiveau(dto.getNiveau());
	}
}
