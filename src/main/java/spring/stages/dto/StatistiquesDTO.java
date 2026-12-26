package spring.stages.dto;

import java.util.LinkedHashMap;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

// DTO regroupant les statistiques globales des stages et du suivi
@Schema(description = "Statistiques globales des stages et de l'encadrement")
public class StatistiquesDTO
{
	@Schema(description = "Nombre de stages regroupés par statut", example = "{\"EN_ATTENTE\": 2, \"EN_COURS\": 5, \"TERMINE\": 3}")
	private Map<String, Long> stagesParStatut = new LinkedHashMap<String, Long>();

	@Schema(description = "Nombre de stages regroupés par entreprise", example = "{\"Vermeg\": 4, \"Sofrecom\": 3}")
	private Map<String, Long> stagesParEntreprise = new LinkedHashMap<String, Long>();

	@Schema(description = "Nombre d'étudiants sans encadrant affecté", example = "2")
	private long etudiantsSansEncadrant;

	public StatistiquesDTO()
	{
		super();
	}

	public StatistiquesDTO(Map<String, Long> stagesParStatut,
			Map<String, Long> stagesParEntreprise,
			long etudiantsSansEncadrant)
	{
		super();
		if (stagesParStatut != null)
			this.stagesParStatut = stagesParStatut;
		if (stagesParEntreprise != null)
			this.stagesParEntreprise = stagesParEntreprise;
		this.etudiantsSansEncadrant = etudiantsSansEncadrant;
	}

	public Map<String, Long> getStagesParStatut()
	{
		return stagesParStatut;
	}

	public void setStagesParStatut(Map<String, Long> stagesParStatut)
	{
		this.stagesParStatut = stagesParStatut;
	}

	public Map<String, Long> getStagesParEntreprise()
	{
		return stagesParEntreprise;
	}

	public void setStagesParEntreprise(Map<String, Long> stagesParEntreprise)
	{
		this.stagesParEntreprise = stagesParEntreprise;
	}

	public long getEtudiantsSansEncadrant()
	{
		return etudiantsSansEncadrant;
	}

	public void setEtudiantsSansEncadrant(long etudiantsSansEncadrant)
	{
		this.etudiantsSansEncadrant = etudiantsSansEncadrant;
	}
}
