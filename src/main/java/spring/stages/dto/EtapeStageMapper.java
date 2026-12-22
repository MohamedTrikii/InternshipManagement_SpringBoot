package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.EtapeStage;
import spring.stages.model.Stage;

// Mapper manuel entre l'entité EtapeStage et EtapeStageDTO
public class EtapeStageMapper
{
	// Convertir une entité EtapeStage en DTO
	public static EtapeStageDTO toDTO(EtapeStage etape)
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
	public static List<EtapeStageDTO> toDTOList(List<EtapeStage> etapes)
	{
		List<EtapeStageDTO> liste = new ArrayList<EtapeStageDTO>();
		if (etapes != null)
		{
			for (EtapeStage e : etapes)
			{
				liste.add(toDTO(e));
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
