package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.Reunion;
import spring.stages.model.Stage;

// DTO représentant une réunion de suivi pour l'API REST
@Schema(description = "Représentation d'une réunion de suivi de stage")
public class ReunionDTO
{
	@Schema(description = "Identifiant unique de la réunion", example = "1")
	private Long id;

	@Schema(description = "Date de la réunion (format yyyy-MM-dd)", example = "2026-03-15")
	@NotNull(message = "La date de réunion est obligatoire")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Africa/Tunis")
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

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Reunion en DTO
	public static ReunionDTO fromEntity(Reunion r)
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
	public static List<ReunionDTO> fromEntityList(List<Reunion> reunions)
	{
		List<ReunionDTO> liste = new ArrayList<ReunionDTO>();
		if (reunions != null)
		{
			for (Reunion r : reunions)
			{
				liste.add(fromEntity(r));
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
