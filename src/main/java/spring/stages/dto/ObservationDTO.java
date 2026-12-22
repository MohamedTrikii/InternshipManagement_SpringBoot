package spring.stages.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant une observation ou recommandation sur un stage
@Schema(description = "Représentation d'une observation et recommandation de l'encadrant")
public class ObservationDTO
{
	@Schema(description = "Identifiant unique de l'observation", example = "1")
	private Long id;

	@Schema(description = "Date de l'observation (format yyyy-MM-dd, date du jour par défaut)", example = "2026-03-20")
	@JsonFormat(pattern = "yyyy-MM-dd")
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
}
