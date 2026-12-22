package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.Reunion;
import spring.stages.model.Stage;

// Mapper manuel entre l'entité Reunion et ReunionDTO
public class ReunionMapper
{
	// Convertir une entité Reunion en DTO
	public static ReunionDTO toDTO(Reunion r)
	{
		if (r == null)
			return null;
		ReunionDTO dto = new ReunionDTO();
		dto.setId(r.getId());
		dto.setDateReunion(r.getDateReunion());
		dto.setSujet(r.getSujet());
		dto.setCompteRendu(r.getCompteRendu());
		if (r.getStage() != null)
			dto.setStageId(r.getStage().getId());
		return dto;
	}

	// Convertir une liste d'entités Reunion en liste de DTO
	public static List<ReunionDTO> toDTOList(List<Reunion> reunions)
	{
		List<ReunionDTO> liste = new ArrayList<ReunionDTO>();
		if (reunions != null)
		{
			for (Reunion r : reunions)
			{
				liste.add(toDTO(r));
			}
		}
		return liste;
	}

	// Convertir un ReunionDTO en entité Reunion rattachée à un stage
	public static Reunion toEntity(ReunionDTO dto, Stage stage)
	{
		if (dto == null)
			return null;
		Reunion r = new Reunion();
		copierChamps(dto, r, stage);
		return r;
	}

	// Copier les champs modifiables du DTO vers une entité Reunion existante
	public static void copierChamps(ReunionDTO dto, Reunion cible, Stage stage)
	{
		cible.setDateReunion(dto.getDateReunion());
		cible.setSujet(dto.getSujet());
		cible.setCompteRendu(dto.getCompteRendu());
		cible.setStage(stage);
	}
}
