package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import spring.stages.model.Observation;
import spring.stages.model.Stage;

// Mapper manuel entre l'entité Observation et ObservationDTO
public class ObservationMapper
{
	// Convertir une entité Observation en DTO
	public static ObservationDTO toDTO(Observation o)
	{
		if (o == null)
			return null;
		ObservationDTO dto = new ObservationDTO();
		dto.setId(o.getId());
		dto.setDateObservation(o.getDateObservation());
		dto.setContenu(o.getContenu());
		dto.setRecommandation(o.getRecommandation());
		if (o.getStage() != null)
			dto.setStageId(o.getStage().getId());
		return dto;
	}

	// Convertir une liste d'entités Observation en liste de DTO
	public static List<ObservationDTO> toDTOList(List<Observation> observations)
	{
		List<ObservationDTO> liste = new ArrayList<ObservationDTO>();
		if (observations != null)
		{
			for (Observation o : observations)
			{
				liste.add(toDTO(o));
			}
		}
		return liste;
	}

	// Convertir un ObservationDTO en entité Observation rattachée à un stage
	public static Observation toEntity(ObservationDTO dto, Stage stage)
	{
		if (dto == null)
			return null;
		Observation o = new Observation();
		o.setDateObservation(dto.getDateObservation() != null ? dto.getDateObservation() : new Date());
		o.setContenu(dto.getContenu());
		o.setRecommandation(dto.getRecommandation());
		o.setStage(stage);
		return o;
	}
}
