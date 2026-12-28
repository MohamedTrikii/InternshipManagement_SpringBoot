package spring.stages.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEtapeStageService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;
import spring.stages.service.WorkflowException;

// Espace de l'enseignant encadrant : ses étudiants et la fiche de suivi de chaque stage.
// L'enseignant connecté est celui choisi sur la page d'accueil (attribut "idUtilisateur" de la session).
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/enseignant") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ENSEIGNANT"})
public class SuiviController
{
	@Autowired // pour l'injection de dépendances
	private IEtudiantService etudiantService;

	@Autowired
	private IStageService stageService;

	@Autowired
	private IEtapeStageService etapeStageService;

	@Autowired
	private ILivrableService livrableService;

	@Autowired
	private IReunionService reunionService;

	@Autowired
	private IObservationService observationService;

	// afficher la liste des étudiants affectés à l'enseignant connecté
	@RequestMapping (value="/etudiants", method=RequestMethod.GET)
	public String etudiants (Model model, HttpSession session,
			// paramètre "motCle" (recherche dans le nom)
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "statut" du stage : Tous, SansStage, EN_ATTENTE, EN_COURS, TERMINE ou ANNULE
			@RequestParam (name="statut", defaultValue="Tous") String statut)
	{
		Long idEnseignant = VerificationAcces.getIdEnseignant(session);
		// profil enseignant non choisi : retour à la page d'accueil
		if (idEnseignant == null)
			return "redirect:/";
		// placer la liste des étudiants encadrés, selon les filtres choisis, dans le "Model"
		model.addAttribute("etudiants", etudiantService.filtrerEtudiantsParEncadrant(idEnseignant, mc, statut));
		// retourner les filtres choisis
		model.addAttribute("motCle", mc);
		model.addAttribute("statut", statut);
		return "mesEtudiants";
	}

	// afficher la fiche de suivi du stage d'un étudiant
	@RequestMapping (value="/suivi", method=RequestMethod.GET)
	public String suivi (Model model, HttpSession session, @RequestParam (name="id") Long id)
	{
		if (VerificationAcces.getIdEnseignant(session) == null)
			return "redirect:/";
		// récupérer l'étudiant : il doit être encadré par l'enseignant connecté
		Etudiant e = etudiantService.getEtudiant(id);
		if (!VerificationAcces.estEncadrant(session, e))
			return "redirect:etudiants";
		model.addAttribute("etudiant", e);
		// récupérer le stage de l'étudiant (il peut ne pas encore en avoir)
		Stage s = stageService.getStageParEtudiant(id);
		model.addAttribute("stage", s);
		if (s != null)
		{
			// placer les étapes, les livrables, les réunions et les observations du stage dans le "Model"
			model.addAttribute("etapes", etapeStageService.listerEtapesParStage(s.getId()));
			model.addAttribute("livrables", livrableService.listerLivrablesParStage(s.getId()));
			model.addAttribute("reunions", reunionService.listerReunionsParStage(s.getId()));
			model.addAttribute("observations", observationService.listerObservationsParStage(s.getId()));
		}
		return "suivi";
	}

	// valider une étape déclarée par l'étudiant puis revenir à la fiche de suivi
	@RequestMapping (value="/validerEtape", method=RequestMethod.GET)
	public String validerEtape (HttpSession session, @RequestParam (name="id") Long id)
	{
		if (VerificationAcces.getIdEnseignant(session) == null)
			return "redirect:/";
		// récupérer l'étape : l'étudiant du stage doit être encadré par l'enseignant connecté
		EtapeStage et = etapeStageService.getEtape(id);
		if (et == null || !VerificationAcces.estEncadrant(session, et.getStage()))
			return "redirect:etudiants";
		etapeStageService.validerEtape(id);
		return "redirect:suivi?id="+et.getStage().getEtudiant().getId();
	}

	// démarrer le stage d'un étudiant encadré, sans attendre sa date de début
	@RequestMapping (value="/demarrerStage", method=RequestMethod.POST)
	public String demarrerStage (HttpSession session, @RequestParam (name="id") Long id, RedirectAttributes ra)
	{
		if (VerificationAcces.getIdEnseignant(session) == null)
			return "redirect:/";
		// l'étudiant du stage doit être encadré par l'enseignant connecté
		Stage s = stageService.getStage(id);
		if (!VerificationAcces.estEncadrant(session, s))
			return "redirect:etudiants";
		try
		{
			stageService.demarrerStage(id);
			ra.addFlashAttribute("message", "Le stage est démarré.");
		}
		catch (WorkflowException e)
		{
			// action refusée : afficher la raison
			ra.addFlashAttribute("erreurWorkflow", e.getMessage());
		}
		return "redirect:suivi?id="+s.getEtudiant().getId();
	}

	// prolonger le stage d'un étudiant encadré (nouvelle date de fin)
	@RequestMapping (value="/prolongerStage", method=RequestMethod.POST)
	public String prolongerStage (HttpSession session, @RequestParam (name="id") Long id,
			@RequestParam (name="dateFin", required=false) @DateTimeFormat (pattern = "yyyy-MM-dd") Date dateFin,
			RedirectAttributes ra)
	{
		if (VerificationAcces.getIdEnseignant(session) == null)
			return "redirect:/";
		// l'étudiant du stage doit être encadré par l'enseignant connecté
		Stage s = stageService.getStage(id);
		if (!VerificationAcces.estEncadrant(session, s))
			return "redirect:etudiants";
		try
		{
			stageService.prolongerStage(id, dateFin);
			ra.addFlashAttribute("message", "Le stage est prolongé.");
		}
		catch (WorkflowException e)
		{
			// action refusée : afficher la raison
			ra.addFlashAttribute("erreurWorkflow", e.getMessage());
		}
		return "redirect:suivi?id="+s.getEtudiant().getId();
	}

	// terminer le stage d'un étudiant encadré (toutes les étapes doivent être validées)
	@RequestMapping (value="/terminerStage", method=RequestMethod.POST)
	public String terminerStage (HttpSession session, @RequestParam (name="id") Long id, RedirectAttributes ra)
	{
		if (VerificationAcces.getIdEnseignant(session) == null)
			return "redirect:/";
		// l'étudiant du stage doit être encadré par l'enseignant connecté
		Stage s = stageService.getStage(id);
		if (!VerificationAcces.estEncadrant(session, s))
			return "redirect:etudiants";
		try
		{
			stageService.terminerStage(id);
			ra.addFlashAttribute("message", "Le stage est terminé.");
		}
		catch (WorkflowException e)
		{
			// action refusée : afficher la raison
			ra.addFlashAttribute("erreurWorkflow", e.getMessage());
		}
		return "redirect:suivi?id="+s.getEtudiant().getId();
	}
}
