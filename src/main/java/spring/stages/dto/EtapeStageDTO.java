package spring.stages.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant une étape de progression d'un stage pour l'API REST
@Schema(description = "Représentation d'une étape de progression d'un stage")
public class EtapeStageDTO
{
	@Schema(description = "Identifiant unique de l'étape", example = "1")
	private Long id;

	@Schema(description = "Libellé de l'étape", example = "Conception de la base de données")
	@NotNull(message = "Le libellé de l'étape est obligatoire")
	@Size(min = 2, max = 100, message = "Le libellé doit contenir entre 2 et 100 caractères")
	private String libelle;

	@Schema(description = "Description des tâches réalisées", example = "Modélisation UML et création des entités JPA")
	@Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
	private String description;

	@Schema(description = "Pourcentage d'avancement déclaré (0 à 100)", example = "75")
	@Min(value = 0, message = "L'avancement doit être compris entre 0 et 100")
	@Max(value = 100, message = "L'avancement doit être compris entre 0 et 100")
	private int avancement;

	@Schema(description = "Date de déclaration par l'étudiant (format yyyy-MM-dd)", example = "2026-03-10")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateDeclaration;

	@Schema(description = "Indique si l'étape a été validée par l'encadrant", example = "false")
	private boolean validee;

	@Schema(description = "Date de validation par l'encadrant (format yyyy-MM-dd)", example = "2026-03-12")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateValidation;

	@Schema(description = "Identifiant du stage concerné", example = "10")
	private Long stageId;

	public EtapeStageDTO()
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

	public String getLibelle()
	{
		return libelle;
	}

	public void setLibelle(String libelle)
	{
		this.libelle = libelle;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public int getAvancement()
	{
		return avancement;
	}

	public void setAvancement(int avancement)
	{
		this.avancement = avancement;
	}

	public Date getDateDeclaration()
	{
		return dateDeclaration;
	}

	public void setDateDeclaration(Date dateDeclaration)
	{
		this.dateDeclaration = dateDeclaration;
	}

	public boolean isValidee()
	{
		return validee;
	}

	public void setValidee(boolean validee)
	{
		this.validee = validee;
	}

	public Date getDateValidation()
	{
		return dateValidation;
	}

	public void setDateValidation(Date dateValidation)
	{
		this.dateValidation = dateValidation;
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
