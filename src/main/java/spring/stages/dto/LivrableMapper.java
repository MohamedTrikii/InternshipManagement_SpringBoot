package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import spring.stages.model.Livrable;
import spring.stages.model.Stage;

// Mapper manuel entre l'entité Livrable et LivrableDTO
public class LivrableMapper
{
	// Convertir une entité Livrable en DTO
	public static LivrableDTO toDTO(Livrable l)
	{
		if (l == null)
			return null;
		LivrableDTO dto = new LivrableDTO();
		dto.setId(l.getId());
		dto.setTitre(l.getTitre());
		dto.setLien(l.getLien());
		dto.setDescription(l.getDescription());
		dto.setDateDepot(l.getDateDepot());
		if (l.getStage() != null)
			dto.setStageId(l.getStage().getId());
		return dto;
	}

	// Convertir une liste d'entités Livrable en liste de DTO
	public static List<LivrableDTO> toDTOList(List<Livrable> livrables)
	{
		List<LivrableDTO> liste = new ArrayList<LivrableDTO>();
		if (livrables != null)
		{
			for (Livrable l : livrables)
			{
				liste.add(toDTO(l));
			}
		}
		return liste;
	}

	// Convertir un LivrableDTO en entité Livrable rattachée à un stage
	public static Livrable toEntity(LivrableDTO dto, Stage stage)
	{
		if (dto == null)
			return null;
		Livrable l = new Livrable();
		l.setTitre(dto.getTitre());
		l.setLien(dto.getLien());
		l.setDescription(dto.getDescription());
		l.setDateDepot(dto.getDateDepot() != null ? dto.getDateDepot() : new Date());
		l.setStage(stage);
		return l;
	}
}
