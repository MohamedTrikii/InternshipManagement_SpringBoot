package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.Enseignant;

// Mapper manuel entre l'entité Enseignant et EnseignantDTO
public class EnseignantMapper
{
	// Convertir une entité Enseignant en EnseignantDTO
	public static EnseignantDTO toDTO(Enseignant e)
	{
		if (e == null)
			return null;
		EnseignantDTO dto = new EnseignantDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setPrenom(e.getPrenom());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		dto.setGrade(e.getGrade());
		dto.setDepartement(e.getDepartement());
		if (e.getEtudiants() != null)
		{
			dto.setNombreEtudiants(e.getEtudiants().size());
		}
		return dto;
	}

	// Convertir une liste d'entités Enseignant en liste de EnseignantDTO
	public static List<EnseignantDTO> toDTOList(List<Enseignant> enseignants)
	{
		List<EnseignantDTO> dtos = new ArrayList<EnseignantDTO>();
		if (enseignants == null)
			return dtos;
		for (Enseignant e : enseignants)
		{
			dtos.add(toDTO(e));
		}
		return dtos;
	}

	// Convertir un EnseignantDTO en nouvelle entité Enseignant
	public static Enseignant toEntity(EnseignantDTO dto)
	{
		if (dto == null)
			return null;
		Enseignant e = new Enseignant();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EnseignantDTO dto, Enseignant e)
	{
		e.setNom(dto.getNom());
		e.setPrenom(dto.getPrenom());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
		e.setGrade(dto.getGrade());
		e.setDepartement(dto.getDepartement());
	}
}
