package spring.stages.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// DTO utilisé pour affecter un enseignant encadrant à un étudiant via l'API REST
@Schema(description = "Requête d'affectation d'un encadrant à un étudiant")
public class AffectationEncadrantDTO
{
	@Schema(description = "Identifiant de l'enseignant encadrant", example = "2")
	@NotNull(message = "L'identifiant de l'enseignant est obligatoire")
	private Long enseignantId;

	public AffectationEncadrantDTO()
	{
		super();
	}

	public AffectationEncadrantDTO(Long enseignantId)
	{
		super();
		this.enseignantId = enseignantId;
	}

	public Long getEnseignantId()
	{
		return enseignantId;
	}

	public void setEnseignantId(Long enseignantId)
	{
		this.enseignantId = enseignantId;
	}
}
