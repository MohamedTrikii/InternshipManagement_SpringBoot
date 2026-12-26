package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.Observation;
import spring.stages.model.Stage;

// DTO représentant une observation ou recommandation sur un stage
@Schema(description = "Représentation d'une observation et recommandation de l'encadrant")
public class ObservationDTO
{
	@Schema(description = "Identifiant unique de l'observation", example = "1")
	private Long id;

	@Schema(description = "Date de l'observation (format yyyy-MM-dd, date du jour par défaut)", example = "2026-03-20")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Africa/Tunis")
	private Date dateObservation;

	@Schema(description = "Contenu de l'observation", example = "Bon avancement sur la couche service et les tests unitaires")
	@NotNull(message = "Le contenu est obligatoire")
	@Size(min = 3, max = 500, message = "Le contenu doit contenir entre 3 et 500 caractères")
	private String contenu;

	@Schema(description = "Recommandation associée", example = "Ajouter la documentation Swagger sur tous les contrôleurs REST")
	@Size(max = 500, message = "La recommandation ne doit pas dépasser 500 caractères")
	private String recommandation;

	@Schema(description = "Identifiant du stage concerné", example = "10")
	private Long stageId;

	public ObservationDTO()
	{
		super();
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public Date getDateObservation()
	{
		return dateObservation;
	}

	public void setDateObservation(Date dateObservation)
	{
		this.dateObservation = dateObservation;
	}

	public String getContenu()
	{
		return contenu;
	}

	public void setContenu(String contenu)
	{
		this.contenu = contenu;
	}

	public String getRecommandation()
	{
		return recommandation;
	}

	public void setRecommandation(String recommandation)
	{
		this.recommandation = recommandation;
	}

	public Long getStageId()
	{
		return stageId;
	}

	public void setStageId(Long stageId)
	{
		this.stageId = stageId;
	}

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Observation en DTO
	public static ObservationDTO fromEntity(Observation o)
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
	public static List<ObservationDTO> fromEntityList(List<Observation> observations)
	{
		List<ObservationDTO> liste = new ArrayList<ObservationDTO>();
		if (observations != null)
		{
			for (Observation o : observations)
			{
				liste.add(fromEntity(o));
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
