package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.Entreprise;

// Mapper manuel entre l'entité Entreprise et EntrepriseDTO
public class EntrepriseMapper
{
	// Convertir une entité Entreprise en EntrepriseDTO
	public static EntrepriseDTO toDTO(Entreprise e)
	{
		if (e == null)
			return null;
		EntrepriseDTO dto = new EntrepriseDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setAdresse(e.getAdresse());
		dto.setSecteur(e.getSecteur());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		if (e.getStages() != null)
		{
			dto.setNombreStages(e.getStages().size());
		}
		return dto;
	}

	// Convertir une liste d'entités Entreprise en liste de EntrepriseDTO
	public static List<EntrepriseDTO> toDTOList(List<Entreprise> entreprises)
	{
		List<EntrepriseDTO> dtos = new ArrayList<EntrepriseDTO>();
		if (entreprises == null)
			return dtos;
		for (Entreprise e : entreprises)
		{
			dtos.add(toDTO(e));
		}
		return dtos;
	}

	// Convertir un EntrepriseDTO en nouvelle entité Entreprise
	public static Entreprise toEntity(EntrepriseDTO dto)
	{
		if (dto == null)
			return null;
		Entreprise e = new Entreprise();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EntrepriseDTO dto, Entreprise e)
	{
		e.setNom(dto.getNom());
		e.setAdresse(dto.getAdresse());
		e.setSecteur(dto.getSecteur());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
	}
}
