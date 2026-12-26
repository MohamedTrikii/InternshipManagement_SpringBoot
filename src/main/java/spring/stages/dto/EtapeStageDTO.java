package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.EtapeStage;
import spring.stages.model.Stage;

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
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Africa/Tunis")
	private Date dateDeclaration;

	@Schema(description = "Indique si l'étape a été validée par l'encadrant", example = "false")
	private boolean validee;

	@Schema(description = "Date de validation par l'encadrant (format yyyy-MM-dd)", example = "2026-03-12")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Africa/Tunis")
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

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité EtapeStage en DTO
	public static EtapeStageDTO fromEntity(EtapeStage etape)
	{
		if (etape == null)
			return null;
		EtapeStageDTO dto = new EtapeStageDTO();
		dto.setId(etape.getId());
		dto.setLibelle(etape.getLibelle());
		dto.setDescription(etape.getDescription());
		dto.setAvancement(etape.getAvancement());
		dto.setDateDeclaration(etape.getDateDeclaration());
		dto.setValidee(etape.isValidee());
		dto.setDateValidation(etape.getDateValidation());
		if (etape.getStage() != null)
			dto.setStageId(etape.getStage().getId());
		return dto;
	}

	// Convertir une liste d'entités EtapeStage en liste de DTO
	public static List<EtapeStageDTO> fromEntityList(List<EtapeStage> etapes)
	{
		List<EtapeStageDTO> liste = new ArrayList<EtapeStageDTO>();
		if (etapes != null)
		{
			for (EtapeStage e : etapes)
			{
				liste.add(fromEntity(e));
			}
		}
		return liste;
	}

	// Convertir un EtapeStageDTO en nouvelle entité EtapeStage (non encore validée)
	public static EtapeStage toEntity(EtapeStageDTO dto, Stage stage)
	{
		if (dto == null)
			return null;
		EtapeStage etape = new EtapeStage();
		etape.setLibelle(dto.getLibelle());
		etape.setDescription(dto.getDescription());
		etape.setAvancement(dto.getAvancement());
		etape.setValidee(false);
		etape.setStage(stage);
		return etape;
	}

	// Copier les champs déclarables par l'étudiant vers une étape existante
	public static void copierChampsDeclaration(EtapeStageDTO dto, EtapeStage cible)
	{
		cible.setLibelle(dto.getLibelle());
		cible.setDescription(dto.getDescription());
		cible.setAvancement(dto.getAvancement());
	}
}
