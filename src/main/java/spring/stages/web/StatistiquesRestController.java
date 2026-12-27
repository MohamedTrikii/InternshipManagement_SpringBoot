package spring.stages.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import spring.stages.dto.StatistiquesDTO;
import spring.stages.service.IStageService;

// Contrôleur REST pour consulter les statistiques globales des stages
@Tag(name = "Statistiques (Admin)", description = "Consultation des statistiques globales des stages (#21)")
@RestController
@RequestMapping(value = "/api/statistiques")
@Secured(value = {"ROLE_ADMIN"})
public class StatistiquesRestController
{
	@Autowired // injection du service stage qui porte les requêtes statistiques
	private IStageService stageService;

	// Retourner les statistiques globales (stages par statut, par entreprise, étudiants sans encadrant)
	@Operation(summary = "Consulter les statistiques globales", description = "Retourne la répartition des stages par statut, par entreprise et le nombre d'étudiants sans encadrant.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Statistiques calculées avec succès")
	})
	@RequestMapping(value = "", method = RequestMethod.GET)
	public StatistiquesDTO getStatistiques()
	{
		return new StatistiquesDTO(
				stageService.compterStagesParStatut(),
				stageService.compterStagesParEntreprise(),
				stageService.compterEtudiantsSansEncadrant());
	}
}
