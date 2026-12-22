package spring.stages.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant une réunion de suivi pour l'API REST
@Schema(description = "Représentation d'une réunion de suivi de stage")
public class ReunionDTO
{
	@Schema(description = "Identifiant unique de la réunion", example = "1")
	private Long id;

	@Schema(description = "Date de la réunion (format yyyy-MM-dd)", example = "2026-03-15")
	@NotNull(message = "La date de réunion est obligatoire")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateReunion;

	@Schema(description = "Sujet de la réunion", example = "Point d'avancement sur l'architecture")
	@NotNull(message = "Le sujet est obligatoire")
	@Size(min = 3, max = 100, message = "Le sujet doit contenir entre 3 et 100 caractères")
	private String sujet;

	@Schema(description = "Compte rendu de la réunion", example = "Validation du modèle de données et des endpoints REST")
	@Size(max = 500, message = "Le compte rendu ne doit pas dépasser 500 caractères")
	private String compteRendu;

	@Schema(description = "Identifiant du stage concerné", example = "10")
	private Long stageId;

	public ReunionDTO()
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

	public Date getDateReunion()
	{
		return dateReunion;
	}

	public void setDateReunion(Date dateReunion)
	{
		this.dateReunion = dateReunion;
	}

	public String getSujet()
	{
		return sujet;
	}

	public void setSujet(String sujet)
	{
		this.sujet = sujet;
	}

	public String getCompteRendu()
	{
		return compteRendu;
	}

	public void setCompteRendu(String compteRendu)
	{
		this.compteRendu = compteRendu;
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
