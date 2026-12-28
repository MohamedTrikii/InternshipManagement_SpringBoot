package spring.stages.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import spring.stages.service.IStageService;

// tâche planifiée : démarrer et terminer les stages selon leurs dates
// (au lancement de l'application, puis toutes les heures : voir application.properties)
@Configuration
@EnableScheduling
public class WorkflowAutomatique
{
	@Autowired
	private IStageService stageService;

	@Scheduled(initialDelayString = "${stages.workflow.delai}", fixedRateString = "${stages.workflow.frequence}")
	public void appliquerDates()
	{
		stageService.demarrerStagesPrevus();
		stageService.terminerStagesPrevus();
	}
}
