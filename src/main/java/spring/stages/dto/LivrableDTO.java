package spring.stages.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import spring.stages.model.Livrable;
import spring.stages.model.Stage;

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
	@Pattern(regexp = "^https?://[^\\s\"'<>]+$", message = "Le lien doit commencer par http:// ou https://")
	private String lien;

	@Schema(description = "Description complémentaire du livrable", example = "Version 1 du rapport incluant l'état de l'art")
	@Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
	private String description;

	@Schema(description = "Date de dépôt (format yyyy-MM-dd, date du jour par défaut)", example = "2026-04-01")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Africa/Tunis")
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

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Livrable en DTO
	public static LivrableDTO fromEntity(Livrable l)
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
	public static List<LivrableDTO> fromEntityList(List<Livrable> livrables)
	{
		List<LivrableDTO> liste = new ArrayList<LivrableDTO>();
		if (livrables != null)
		{
			for (Livrable l : livrables)
			{
				liste.add(fromEntity(l));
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
