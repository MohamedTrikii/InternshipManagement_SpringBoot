package spring.stages.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/admin/stage") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ADMIN"})
public class StageController
{
	@Autowired // pour l'injection de dépendances
	private IStageService stageService;

	@Autowired
	private IEtudiantService etudiantService;

	@Autowired
	private IEntrepriseService entrepriseService;

	// nom logique pour accéder à l'action "index" ou méthode "index"
	@RequestMapping (value = "/index")
	public String index (Model model,
			// paramètre pour le numéro de la page (0 par défaut)
			@RequestParam (name="page" , defaultValue ="0") int p,
			// paramètre "motCle" (recherche dans le sujet)
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "statut" : Tous, EN_ATTENTE, EN_COURS ou TERMINE
			@RequestParam (name="statut", defaultValue="Tous") String statut)
	{
		// récupérer la page numero "p" (de taille 6) des stages selon le mot clé et le statut
		Page <Stage> pg = stageService.chercherStages(mc, statut, p, 6);
		// nombre total des pages
		int nbrePages = pg.getTotalPages();
		// créer un tableau d'entier qui contient les numéros des pages
		int [] pages = new int[nbrePages];
		for (int i = 0 ; i < nbrePages; i++)
		{
			pages[i] = i;
		}
		// placer le tableau dans le "Model"
		model.addAttribute("pages", pages);
		// placer la page des stages dans le "Model" comme un attribut
		model.addAttribute("pageStages", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
		// retourner la valeur du statut choisi
		model.addAttribute("statut", statut);
		// retourner le nom de la vue WEB à afficher
		return "stages";
	}

	// afficher le formulaire de saisie d'un nouveau stage
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formStage (Model model)
	{
		// un nouveau stage est "en attente"
		Stage s = new Stage();
		s.setStatut(Stage.EN_ATTENTE);
		model.addAttribute("stage", s);
		// placer les listes des "select" dans le "Model"
		placerListes(model, s);
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formStage";
	}

	// enregistrer le nouveau stage
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, @Valid Stage stage, BindingResult bindingResult)
	{
		if (bindingResult.hasErrors())
		{
			// en cas d'erreurs de validation : réafficher le formulaire avec ses listes
			placerListes(model, stage);
			return "formStage";
		}
		// sinon : enregistrer le stage dans la BD
		stageService.ajouterStage(stage);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationStage";
	}

	// afficher le formulaire de modification d'un stage (dont le statut)
	@RequestMapping (value="/edit", method=RequestMethod.GET)
	public String edit (Model model, @RequestParam (name="id") Long id)
	{
		// récupérer le stage ayant l'id spécifié
		Stage s = stageService.getStage(id);
		if (s == null)
			return "redirect:index";
		// placer le stage trouvé et les listes des "select" dans le modèle
		model.addAttribute("stage", s);
		placerListes(model, s);
		// rediriger l'affichage vers la vue "editStage"
		return "editStage";
	}

	// enregistrer les modifications d'un stage
	@RequestMapping (value="/update", method=RequestMethod.POST)
	public String update (Model model, @Valid Stage stage, BindingResult bindingResult)
	{
		if (bindingResult.hasErrors())
		{
			// en cas d'erreurs de validation : réafficher le formulaire avec ses listes
			placerListes(model, stage);
			return "editStage";
		}
		// enregistrer les modifications dans la BD
		stageService.modifierStage(stage);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationStage";
	}

	// supprimer un stage puis revenir à la même page de la liste
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (Long id, int page, String motCle, String statut)
	{
		Stage s = stageService.getStage(id);
		// un stage qui a déjà un suivi (réunions, observations, étapes, livrables) n'est pas supprimé
		if (s != null && (!s.getReunions().isEmpty() || !s.getObservations().isEmpty()
				|| !s.getEtapes().isEmpty() || !s.getLivrables().isEmpty()))
			return "redirect:index?page="+page+"&motCle="+motCle+"&statut="+statut+"&erreur=suivi";
		stageService.supprimerStage(id);
		return "redirect:index?page="+page+"&motCle="+motCle+"&statut="+statut;
	}

	// afficher les statistiques des stages
	@RequestMapping (value="/statistiques", method=RequestMethod.GET)
	public String statistiques (Model model)
	{
		// nombre de stages par statut et par entreprise
		model.addAttribute("stagesParStatut", stageService.compterStagesParStatut());
		model.addAttribute("stagesParEntreprise", stageService.compterStagesParEntreprise());
		// nombre total de stages
		model.addAttribute("nbreStages", stageService.listerStages().size());
		// étudiants qui n'ont pas encore d'encadrant
		model.addAttribute("nbreSansEncadrant", stageService.compterEtudiantsSansEncadrant());
		model.addAttribute("etudiantsSansEncadrant", etudiantService.listerEtudiantsSansEncadrant());
		return "statistiques";
	}

	// placer dans le "Model" les listes des composants "select" du formulaire
	private void placerListes (Model model, Stage stage)
	{
		// un étudiant n'a qu'un seul stage : on propose les étudiants sans stage
		// et l'étudiant du stage affiché (en modification)
		List <Etudiant> etudiants = new ArrayList<Etudiant>();
		for (Etudiant e : etudiantService.listerEtudiants())
		{
			boolean estEtudiantDuStage = stage.getEtudiant() != null && e.getId().equals(stage.getEtudiant().getId());
			if (e.getStage() == null || estEtudiantDuStage)
			{
				etudiants.add(e);
			}
		}
		model.addAttribute("etudiants", etudiants);
		model.addAttribute("entreprises", entrepriseService.listerEntreprises());
	}
}
