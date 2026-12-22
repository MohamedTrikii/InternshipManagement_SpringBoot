package spring.stages.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant un livrable déposé par l'étudiant pour l'API REST
@Schema(description = "Représentation d'un livrable déposé par l'étudiant")
public class LivrableDTO
{
	@Schema(description = "Identifiant unique du livrable", example = "1")
	private Long id;

	@Schema(description = "Titre du livrable", example = "Rapport intermédiaire")
	@NotNull(message = "Le titre du livrable est obligatoire")
	@Size(min = 2, max = 100, message = "Le titre doit contenir entre 2 et 100 caractères")
	private String titre;

	@Schema(description = "Lien vers le livrable (Git, Drive, etc.)", example = "https://github.com/exemple/rapport-stage")
	@NotNull(message = "Le lien du livrable est obligatoire")
	@Size(min = 3, max = 255, message = "Le lien doit contenir entre 3 et 255 caractères")
	private String lien;

	@Schema(description = "Description complémentaire du livrable", example = "Version 1 du rapport incluant l'état de l'art")
	@Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
	private String description;

	@Schema(description = "Date de dépôt (format yyyy-MM-dd, date du jour par défaut)", example = "2026-04-01")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateDepot;

	@Schema(description = "Identifiant du stage concerné", example = "10")
	private Long stageId;

	public LivrableDTO()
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

	public String getTitre()
	{
		return titre;
	}

	public void setTitre(String titre)
	{
		this.titre = titre;
	}

	public String getLien()
	{
		return lien;
	}

	public void setLien(String lien)
	{
		this.lien = lien;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public Date getDateDepot()
	{
		return dateDepot;
	}

	public void setDateDepot(Date dateDepot)
	{
		this.dateDepot = dateDepot;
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
