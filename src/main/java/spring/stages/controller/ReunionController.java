package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// Réunions de suivi gérées par l'enseignant encadrant (espace enseignant).
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/enseignant/reunion") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ENSEIGNANT"})
public class ReunionController
{
	@Autowired // pour l'injection de dépendances
	private IReunionService reunionService;

	@Autowired
	private IStageService stageService;

	// afficher le formulaire de saisie d'une nouvelle réunion pour un stage
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formReunion (Model model, HttpSession session, @RequestParam (name="idStage") Long idStage)
	{
		Stage s = stageService.getStage(idStage);
		// seul l'encadrant de l'étudiant peut ajouter une réunion
		if (!VerificationAcces.estEncadrant(session, s))
			return "redirect:/enseignant/etudiants";
		// placer un objet de type "Reunion" (rattaché au stage) dans le modèle
		Reunion r = new Reunion();
		r.setStage(s);
		model.addAttribute("reunion", r);
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formReunion";
	}

	// enregistrer la nouvelle réunion
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, HttpSession session, @Valid Reunion reunion, BindingResult bindingResult)
	{
		if (!VerificationAcces.estEncadrant(session, reunion.getStage()))
			return "redirect:/enseignant/etudiants";
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formReunion";
		// sinon : enregistrer la réunion dans la BD
		reunionService.ajouterReunion(reunion);
		// revenir à la fiche de suivi de l'étudiant
		return "redirect:/enseignant/suivi?id="+reunion.getStage().getEtudiant().getId();
	}

	// afficher le formulaire de modification d'une réunion
	@RequestMapping (value="/edit", method=RequestMethod.GET)
	public String edit (Model model, HttpSession session, @RequestParam (name="id") Long id)
	{
		// récupérer la réunion ayant l'id spécifié
		Reunion r = reunionService.getReunion(id);
		if (r == null || !VerificationAcces.estEncadrant(session, r.getStage()))
			return "redirect:/enseignant/etudiants";
		// placer la réunion trouvée dans le modèle
		model.addAttribute("reunion", r);
		// rediriger l'affichage vers la vue "editReunion"
		return "editReunion";
	}

	// enregistrer les modifications d'une réunion
	@RequestMapping (value="/update", method=RequestMethod.POST)
	public String update (Model model, HttpSession session, @Valid Reunion reunion, BindingResult bindingResult)
	{
		// vérifier aussi la réunion enregistrée dans la BD (l'id reçu du formulaire peut être modifié)
		Reunion r = reunion.getId() == null ? null : reunionService.getReunion(reunion.getId());
		if (r == null || !VerificationAcces.estEncadrant(session, r.getStage())
				|| !VerificationAcces.estEncadrant(session, reunion.getStage()))
			return "redirect:/enseignant/etudiants";
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "editReunion";
		// enregistrer les modifications dans la BD
		reunionService.modifierReunion(reunion);
		// revenir à la fiche de suivi de l'étudiant
		return "redirect:/enseignant/suivi?id="+reunion.getStage().getEtudiant().getId();
	}

	// supprimer une réunion puis revenir à la fiche de suivi
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (HttpSession session, Long id)
	{
		Reunion r = reunionService.getReunion(id);
		if (r == null || !VerificationAcces.estEncadrant(session, r.getStage()))
			return "redirect:/enseignant/etudiants";
		Long idEtudiant = r.getStage().getEtudiant().getId();
		reunionService.supprimerReunion(id);
		return "redirect:/enseignant/suivi?id="+idEtudiant;
	}
}
