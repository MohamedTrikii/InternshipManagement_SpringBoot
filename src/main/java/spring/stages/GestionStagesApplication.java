package spring.stages;

import java.sql.Date;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtapeStageRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.LivrableRepository;
import spring.stages.repository.ObservationRepository;
import spring.stages.repository.ReunionRepository;
import spring.stages.repository.StageRepository;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;

@SpringBootApplication
public class GestionStagesApplication
{
	public static void main(String[] args)
	{
		// démarrer Spring Boot (lecture de application.properties et mécanisme ORM)
		ApplicationContext contexte = SpringApplication.run(GestionStagesApplication.class, args);

		// récupérer les repositories depuis le contexte Spring (style JPA-06)
		EnseignantRepository enseignantRepos = contexte.getBean(EnseignantRepository.class);
		EntrepriseRepository entrepriseRepos = contexte.getBean(EntrepriseRepository.class);
		EtudiantRepository etudiantRepos = contexte.getBean(EtudiantRepository.class);
		StageRepository stageRepos = contexte.getBean(StageRepository.class);
		ReunionRepository reunionRepos = contexte.getBean(ReunionRepository.class);
		ObservationRepository observationRepos = contexte.getBean(ObservationRepository.class);
		EtapeStageRepository etapeStageRepos = contexte.getBean(EtapeStageRepository.class);
		LivrableRepository livrableRepos = contexte.getBean(LivrableRepository.class);
		// les services créent aussi le compte des personnes ajoutées
		IPersonneService personneService = contexte.getBean(IPersonneService.class);
		IEnseignantService enseignantService = contexte.getBean(IEnseignantService.class);
		IEtudiantService etudiantService = contexte.getBean(IEtudiantService.class);

		// ajouter l'administrateur s'il n'existe pas
		if (personneService.getPersonne("admin") == null)
			personneService.ajouterAdmin();

		// insérer le jeu d'essai uniquement si la base est vide (count() == 0)
		if (enseignantRepos.count() == 0 && entrepriseRepos.count() == 0 && etudiantRepos.count() == 0)
		{
			// 1. Insertion de 3 enseignants
			Enseignant ens1 = enseignantService.ajouterEnseignant(new Enseignant(
					"Zayani", "Mohamed", "mohamed.zayani@iit.tn", "21100200", "Maître-Assistant", "Génie Logiciel"));
			Enseignant ens2 = enseignantService.ajouterEnseignant(new Enseignant(
					"Manaa", "Mohamed", "mohamed.manaa@iit.tn", "22300400", "Professeur", "Systèmes d'Information"));
			Enseignant ens3 = enseignantService.ajouterEnseignant(new Enseignant(
					"Koubaa", "Mohamed", "mohamed.koubaa@iit.tn", "23500600", "Assistant", "Réseaux et Sécurité"));

			// 2. Insertion de 3 entreprises d'accueil
			Entreprise ent1 = new Entreprise();
			ent1.setNom("Vermeg Tunisia");
			ent1.setAdresse("Lac 2, Tunis");
			ent1.setSecteur("FinTech");
			ent1.setEmail("stages@vermeg.com");
			ent1.setTelephone("71100100");
			ent1 = entrepriseRepos.save(ent1);

			Entreprise ent2 = new Entreprise();
			ent2.setNom("Telnet Holding");
			ent2.setAdresse("Technopole El Ghazala, Ariana");
			ent2.setSecteur("Ingénierie Logicielle");
			ent2.setEmail("rh@telnet.com.tn");
			ent2.setTelephone("71200200");
			ent2 = entrepriseRepos.save(ent2);

			Entreprise ent3 = new Entreprise();
			ent3.setNom("Sofrecom Tunisie");
			ent3.setAdresse("Centre Urbain Nord, Tunis");
			ent3.setSecteur("Télécoms & IT");
			ent3.setEmail("contact@sofrecom.tn");
			ent3.setTelephone("71300300");
			ent3 = entrepriseRepos.save(ent3);

			// 3. Insertion de 6 étudiants (5 avec encadrant, 1 sans encadrant)
			Etudiant etu1 = new Etudiant("Triki", "Mohamed", "mohamed.triki@iit.tn", "50100101", "GLID301", "3ème année GLID");
			etu1.setEncadrant(ens1);
			etu1 = etudiantService.ajouterEtudiant(etu1);

			Etudiant etu2 = new Etudiant("Kammoun", "Tasnime", "tasnime.kammoun@iit.tn", "50100102", "GLID302", "3ème année GLID");
			etu2.setEncadrant(ens1);
			etu2 = etudiantService.ajouterEtudiant(etu2);

			Etudiant etu3 = new Etudiant("Kallel", "Amina", "amina.kallel@iit.tn", "50100103", "GLID303", "3ème année GLID");
			etu3.setEncadrant(ens2);
			etu3 = etudiantService.ajouterEtudiant(etu3);

			Etudiant etu4 = new Etudiant("Ben Abdallah", "Ibrahim", "ibrahim.benabdallah@iit.tn", "50100104", "GLID304", "3ème année GLID");
			etu4.setEncadrant(ens2);
			etu4 = etudiantService.ajouterEtudiant(etu4);

			Etudiant etu5 = new Etudiant("Souissi", "Skandar", "skandar.souissi@iit.tn", "50100105", "GLID305", "3ème année GLID");
			etu5.setEncadrant(ens3);
			etu5 = etudiantService.ajouterEtudiant(etu5);

			Etudiant etu6 = new Etudiant("Koubaa", "Yassine", "yassine.koubaa@iit.tn", "50100106", "GLID306", "3ème année GLID");
			etu6 = etudiantService.ajouterEtudiant(etu6);

			// 4. Insertion des stages
			Stage stg1 = new Stage();
			stg1.setSujet("Développement d'une application web de gestion des équipements réseau");
			stg1.setDescription("Conception et réalisation d'une application Spring Boot / Thymeleaf avec une API REST.");
			stg1.setDateDebut(Date.valueOf("2026-10-01"));
			stg1.setDateFin(Date.valueOf("2027-01-31"));
			stg1.setStatut(Stage.EN_COURS);
			stg1.setEtudiant(etu1);
			stg1.setEntreprise(ent2);
			stg1 = stageRepos.save(stg1);

			Stage stg2 = new Stage();
			stg2.setSujet("Mise en place d'une plateforme de monitoring IoT");
			stg2.setDescription("Collecte et visualisation temps réel des capteurs industriels.");
			stg2.setDateDebut(Date.valueOf("2026-10-15"));
			stg2.setDateFin(Date.valueOf("2027-02-15"));
			stg2.setStatut(Stage.EN_COURS);
			stg2.setEtudiant(etu2);
			stg2.setEntreprise(ent2);
			stg2 = stageRepos.save(stg2);

			Stage stg3 = new Stage();
			stg3.setSujet("Automatisation des tests API avec CI/CD");
			stg3.setDescription("Pipeline Jenkins et suite de tests automatisés REST.");
			stg3.setDateDebut(Date.valueOf("2026-01-10"));
			stg3.setDateFin(Date.valueOf("2026-04-30"));
			stg3.setStatut(Stage.TERMINE);
			stg3.setEtudiant(etu3);
			stg3.setEntreprise(ent3);
			stg3 = stageRepos.save(stg3);

			Stage stg4 = new Stage();
			stg4.setSujet("Refonte de l'architecture microservices de facturation");
			stg4.setDescription("Migration vers Spring Boot 3 et conteneurisation Docker.");
			stg4.setDateDebut(Date.valueOf("2027-02-01"));
			stg4.setDateFin(Date.valueOf("2027-05-31"));
			stg4.setStatut(Stage.EN_ATTENTE);
			stg4.setEtudiant(etu4);
			stg4.setEntreprise(ent1);
			stg4 = stageRepos.save(stg4);

			// 5. Insertion des réunions de suivi
			Reunion r1 = new Reunion();
			r1.setDateReunion(Date.valueOf("2026-10-08"));
			r1.setSujet("Lancement du stage et validation du cahier des charges");
			r1.setCompteRendu("Périmètre fonctionnel validé avec le tuteur entreprise.");
			r1.setStage(stg1);
			reunionRepos.save(r1);

			Reunion r2 = new Reunion();
			r2.setDateReunion(Date.valueOf("2026-11-12"));
			r2.setSujet("Revue de l'architecture et du modèle de données");
			r2.setCompteRendu("Schéma JPA validé, début de l'implémentation des services.");
			r2.setStage(stg1);
			reunionRepos.save(r2);

			Reunion r3 = new Reunion();
			r3.setDateReunion(Date.valueOf("2026-10-27"));
			r3.setSujet("Point d'avancement sur le module d'acquisition IoT");
			r3.setCompteRendu("Protocole MQTT opérationnel en environnement de test.");
			r3.setStage(stg2);
			reunionRepos.save(r3);

			// 6. Insertion des observations de l'encadrant
			Observation obs1 = new Observation();
			obs1.setDateObservation(Date.valueOf("2026-11-13"));
			obs1.setContenu("Très bonne maîtrise du modèle de persistance Spring Data JPA.");
			obs1.setRecommandation("Ajouter des tests unitaires sur les requêtes personnalisées.");
			obs1.setStage(stg1);
			observationRepos.save(obs1);

			Observation obs2 = new Observation();
			obs2.setDateObservation(Date.valueOf("2026-04-20"));
			obs2.setContenu("Suite de tests CI/CD complète et bien documentée.");
			obs2.setRecommandation("Finaliser la rédaction du rapport de fin de stage.");
			obs2.setStage(stg3);
			observationRepos.save(obs2);

			// 7. Insertion des étapes de stage
			EtapeStage etape1 = new EtapeStage();
			etape1.setLibelle("Étude préalable et conception UML");
			etape1.setDescription("Analyse des besoins et diagrammes de classes / séquence.");
			etape1.setAvancement(100);
			etape1.setDateDeclaration(Date.valueOf("2026-10-20"));
			etape1.setValidee(true);
			etape1.setDateValidation(Date.valueOf("2026-10-22"));
			etape1.setStage(stg1);
			etapeStageRepos.save(etape1);

			EtapeStage etape2 = new EtapeStage();
			etape2.setLibelle("Développement de la couche persistance et API REST");
			etape2.setDescription("Entités JPA, repositories, services et contrôleurs REST.");
			etape2.setAvancement(65);
			etape2.setDateDeclaration(Date.valueOf("2026-12-10"));
			etape2.setValidee(false);
			etape2.setStage(stg1);
			etapeStageRepos.save(etape2);

			EtapeStage etape3 = new EtapeStage();
			etape3.setLibelle("Intégration du broker MQTT");
			etape3.setDescription("Configuration du broker et réception des trames capteurs.");
			etape3.setAvancement(80);
			etape3.setDateDeclaration(Date.valueOf("2026-11-10"));
			etape3.setValidee(true);
			etape3.setDateValidation(Date.valueOf("2026-11-12"));
			etape3.setStage(stg2);
			etapeStageRepos.save(etape3);

			// 8. Insertion des livrables
			Livrable liv1 = new Livrable();
			liv1.setTitre("Cahier des charges et dossier de conception");
			liv1.setLien("https://github.com/iit-glid3/stage-telnet/blob/main/docs/conception.pdf");
			liv1.setDescription("Document de spécification fonctionnelle et diagrammes UML.");
			liv1.setDateDepot(Date.valueOf("2026-10-21"));
			liv1.setStage(stg1);
			livrableRepos.save(liv1);

			Livrable liv2 = new Livrable();
			liv2.setTitre("Dépôt code source backend Spring Boot");
			liv2.setLien("https://github.com/iit-glid3/stage-telnet");
			liv2.setDescription("Version intermédiaire incluant les entités, services et API REST.");
			liv2.setDateDepot(Date.valueOf("2026-12-12"));
			liv2.setStage(stg1);
			livrableRepos.save(liv2);

			Livrable liv3 = new Livrable();
			liv3.setTitre("Rapport final et présentation soutenance");
			liv3.setLien("https://drive.google.com/file/d/exemple-rapport-sofrecom");
			liv3.setDescription("Rapport complet validé par l'entreprise d'accueil.");
			liv3.setDateDepot(Date.valueOf("2026-04-28"));
			liv3.setStage(stg3);
			livrableRepos.save(liv3);
		}
	}
}
