package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

// Mapper manuel entre l'entité Stage et StageDTO
public class StageMapper
{
	// Convertir une entité Stage en StageDTO
	public static StageDTO toDTO(Stage s)
	{
		if (s == null)
			return null;
		StageDTO dto = new StageDTO();
		dto.setId(s.getId());
		dto.setSujet(s.getSujet());
		dto.setDescription(s.getDescription());
		dto.setDateDebut(s.getDateDebut());
		dto.setDateFin(s.getDateFin());
		dto.setStatut(s.getStatut());
		if (s.getEtudiant() != null)
		{
			dto.setEtudiantId(s.getEtudiant().getId());
			dto.setEtudiantNom(s.getEtudiant().getPrenom() + " " + s.getEtudiant().getNom());
		}
		if (s.getEntreprise() != null)
		{
			dto.setEntrepriseId(s.getEntreprise().getId());
			dto.setEntrepriseNom(s.getEntreprise().getNom());
		}
		return dto;
	}

	// Convertir une liste d'entités Stage en liste de StageDTO
	public static List<StageDTO> toDTOList(List<Stage> stages)
	{
		List<StageDTO> dtos = new ArrayList<StageDTO>();
		if (stages == null)
			return dtos;
		for (Stage s : stages)
		{
			dtos.add(toDTO(s));
		}
		return dtos;
	}

	// Convertir un StageDTO en nouvelle entité Stage
	public static Stage toEntity(StageDTO dto, Etudiant etudiant, Entreprise entreprise)
	{
		if (dto == null)
			return null;
		Stage s = new Stage();
		copierChamps(dto, s, etudiant, entreprise);
		return s;
	}

	// Copier les champs modifiables du DTO vers une entité Stage existante
	public static void copierChamps(StageDTO dto, Stage s, Etudiant etudiant, Entreprise entreprise)
	{
		s.setSujet(dto.getSujet());
		s.setDescription(dto.getDescription());
		s.setDateDebut(dto.getDateDebut());
		s.setDateFin(dto.getDateFin());
		if (dto.getStatut() != null && !dto.getStatut().trim().isEmpty())
		{
			s.setStatut(dto.getStatut());
		}
		else if (s.getStatut() == null || s.getStatut().trim().isEmpty())
		{
			s.setStatut(Stage.EN_ATTENTE);
		}
		s.setEtudiant(etudiant);
		s.setEntreprise(entreprise);
	}
}
