package spring.stages.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import spring.stages.service.IStageService;

// tâche planifiée : démarrer les stages dont la date de début est arrivée
// (au lancement de l'application, puis toutes les heures : voir application.properties)
@Configuration
@EnableScheduling
public class DemarrageAutomatique
{
	@Autowired
	private IStageService stageService;

	@Scheduled(initialDelayString = "${stages.demarrage.delai}", fixedRateString = "${stages.demarrage.frequence}")
	public void demarrerStages()
	{
		stageService.demarrerStagesPrevus();
	}
}
