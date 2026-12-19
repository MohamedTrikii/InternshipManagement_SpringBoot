package spring.stages.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import spring.stages.model.Observation;
import spring.stages.model.Stage;
import spring.stages.service.IObservationService;
import spring.stages.service.IStageService;

// Observations et recommandations ajoutées par l'enseignant encadrant (espace enseignant).
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/enseignant/observation") // nom logique dans l'URL pour accéder au contrôleur
public class ObservationController
{
	@Autowired // pour l'injection de dépendances
	private IObservationService observationService;

	@Autowired
	private IStageService stageService;

	// afficher le formulaire de saisie d'une nouvelle observation pour un stage
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formObservation (Model model, HttpSession session, @RequestParam (name="idStage") Long idStage)
	{
		Stage s = stageService.getStage(idStage);
		// seul l'encadrant de l'étudiant peut ajouter une observation
		if (!estEncadrant(session, s))
			return "redirect:/enseignant/etudiants";
		// placer un objet de type "Observation" (rattaché au stage, daté du jour) dans le modèle
		Observation o = new Observation();
		o.setStage(s);
		o.setDateObservation(new Date());
		model.addAttribute("observation", o);
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formObservation";
	}

	// enregistrer la nouvelle observation
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, HttpSession session, @Valid Observation observation, BindingResult bindingResult)
	{
		if (!estEncadrant(session, observation.getStage()))
			return "redirect:/enseignant/etudiants";
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formObservation";
		// sinon : enregistrer l'observation dans la BD
		observationService.ajouterObservation(observation);
		// revenir à la fiche de suivi de l'étudiant
		return "redirect:/enseignant/suivi?id="+observation.getStage().getEtudiant().getId();
	}

	// supprimer une observation puis revenir à la fiche de suivi
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (HttpSession session, Long id)
	{
		Observation o = observationService.getObservation(id);
		if (o == null || !estEncadrant(session, o.getStage()))
			return "redirect:/enseignant/etudiants";
		Long idEtudiant = o.getStage().getEtudiant().getId();
		observationService.supprimerObservation(id);
		return "redirect:/enseignant/suivi?id="+idEtudiant;
	}

	// vérifier que l'enseignant connecté est l'encadrant de l'étudiant du stage
	private boolean estEncadrant (HttpSession session, Stage s)
	{
		if (!"ENSEIGNANT".equals(session.getAttribute("profil")) || s == null
				|| s.getEtudiant() == null || s.getEtudiant().getEncadrant() == null)
			return false;
		return s.getEtudiant().getEncadrant().getId().equals(session.getAttribute("idUtilisateur"));
	}
}
