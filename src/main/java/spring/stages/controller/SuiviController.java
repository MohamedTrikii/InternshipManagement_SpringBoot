package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// Espace de l'enseignant encadrant : ses étudiants et la fiche de suivi de chaque stage.
// L'enseignant connecté est celui choisi sur la page d'accueil (attribut "idUtilisateur" de la session).
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/enseignant") // nom logique dans l'URL pour accéder au contrôleur
public class SuiviController
{
	@Autowired // pour l'injection de dépendances
	private IEtudiantService etudiantService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeStageService;

	@Autowired
	private IReunionService reunionService;

	@Autowired
	private IObservationService observationService;

	// afficher la liste des étudiants affectés à l'enseignant connecté
	@RequestMapping (value="/etudiants", method=RequestMethod.GET)
	public String etudiants (Model model, HttpSession session)
	{
		Long idEnseignant = getIdEnseignant(session);
		// profil enseignant non choisi : retour à la page d'accueil
		if (idEnseignant == null)
			return "redirect:/";
		// placer la liste des étudiants encadrés dans le "Model"
		model.addAttribute("etudiants", etudiantService.listerEtudiantsParEncadrant(idEnseignant));
		return "mesEtudiants";
	}

	// afficher la fiche de suivi du stage d'un étudiant
	@RequestMapping (value="/suivi", method=RequestMethod.GET)
	public String suivi (Model model, HttpSession session, @RequestParam (name="id") Long id)
	{
		Long idEnseignant = getIdEnseignant(session);
		if (idEnseignant == null)
			return "redirect:/";
		// récupérer l'étudiant : il doit être encadré par l'enseignant connecté
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null || e.getEncadrant() == null || !e.getEncadrant().getId().equals(idEnseignant))
			return "redirect:etudiants";
		model.addAttribute("etudiant", e);
		// récupérer le stage de l'étudiant (il peut ne pas encore en avoir)
		Stage s = stageService.getStageParEtudiant(id);
		model.addAttribute("stage", s);
		if (s != null)
		{
			// placer les étapes, les réunions et les observations du stage dans le "Model"
			model.addAttribute("etapes", etapeStageService.listerEtapesParStage(s.getId()));
			model.addAttribute("reunions", reunionService.listerReunionsParStage(s.getId()));
			model.addAttribute("observations", observationService.listerObservationsParStage(s.getId()));
		}
		return "suivi";
	}

	// valider une étape déclarée par l'étudiant puis revenir à la fiche de suivi
	@RequestMapping (value="/validerEtape", method=RequestMethod.GET)
	public String validerEtape (HttpSession session, @RequestParam (name="id") Long id)
	{
		Long idEnseignant = getIdEnseignant(session);
		if (idEnseignant == null)
			return "redirect:/";
		// récupérer l'étape : l'étudiant du stage doit être encadré par l'enseignant connecté
		EtapeStage et = etapeStageService.getEtape(id);
		if (et == null || et.getStage().getEtudiant().getEncadrant() == null
				|| !et.getStage().getEtudiant().getEncadrant().getId().equals(idEnseignant))
			return "redirect:etudiants";
		etapeStageService.validerEtape(id);
		return "redirect:suivi?id="+et.getStage().getEtudiant().getId();
	}

	// retourner l'id de l'enseignant connecté (null si le profil choisi n'est pas "ENSEIGNANT")
	private Long getIdEnseignant (HttpSession session)
	{
		if (!"ENSEIGNANT".equals(session.getAttribute("profil")))
			return null;
		return (Long) session.getAttribute("idUtilisateur");
	}
}
