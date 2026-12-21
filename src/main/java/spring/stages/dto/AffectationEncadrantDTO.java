package spring.stages.dto;

import jakarta.validation.constraints.NotNull;

// DTO utilisé pour affecter un enseignant encadrant à un étudiant via l'API REST
public class AffectationEncadrantDTO
{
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
