package spring.stages.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;
import spring.stages.service.WorkflowException;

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
			// paramètre pour le numéro de la page (1 par défaut)
			@RequestParam (name="page" , defaultValue ="1") int p,
			// paramètre "motCle" (recherche dans le sujet)
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "statut" : Tous, EN_ATTENTE, EN_COURS, TERMINE ou ANNULE
			@RequestParam (name="statut", defaultValue="Tous") String statut,
			// paramètre "idEntreprise" (vide pour toutes les entreprises)
			@RequestParam (name="idEntreprise", required=false) Long idEntreprise,
			// stages qui commencent à partir de "dateDu" et jusqu'à "dateAu" (chaque date est facultative)
			@RequestParam (name="dateDu", required=false) @DateTimeFormat (pattern = "yyyy-MM-dd") Date dateDu,
			@RequestParam (name="dateAu", required=false) @DateTimeFormat (pattern = "yyyy-MM-dd") Date dateAu)
	{
		// la première page porte le numéro 1 à l'affichage, mais 0 pour Spring Data (d'où "p - 1")
		if (p < 1)
			p = 1;
		// récupérer la page numero "p" (de taille 6) des stages selon les filtres choisis
		Page <Stage> pg = stageService.filtrerStages(mc, statut, idEntreprise, dateDu, dateAu, p - 1, 6);
		// page devenue vide (après une suppression par exemple) : revenir à la dernière page
		if (p > pg.getTotalPages() && pg.getTotalPages() > 0)
		{
			p = pg.getTotalPages();
			pg = stageService.filtrerStages(mc, statut, idEntreprise, dateDu, dateAu, p - 1, 6);
		}
		// nombre total des pages
		int nbrePages = pg.getTotalPages();
		// créer un tableau d'entier qui contient les numéros des pages
		int [] pages = new int[nbrePages];
		for (int i = 0 ; i < nbrePages; i++)
		{
			pages[i] = i + 1;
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
		// retourner l'entreprise et les dates choisies
		model.addAttribute("idEntreprise", idEntreprise);
		model.addAttribute("dateDu", dateDu);
		model.addAttribute("dateAu", dateAu);
		// placer la liste des entreprises du "select" dans le "Model"
		model.addAttribute("entreprises", entrepriseService.listerEntreprises());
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
		// premier état du workflow, quelle que soit la valeur envoyée
		stage.setStatut(Stage.EN_ATTENTE);
		verifierStage(stage, bindingResult);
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

	// afficher le formulaire de modification d'un stage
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
		// supprimé entre-temps (dans un autre onglet par exemple)
		Stage existant = stageService.getStage(stage.getId());
		if (existant == null)
			return "redirect:index?erreur=introuvable";
		// le statut ne change pas ici : il suit le workflow (demarrer et annuler)
		stage.setStatut(existant.getStatut());
		verifierStage(stage, bindingResult);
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

	// démarrer un stage en attente
	@RequestMapping (value="/demarrer", method=RequestMethod.POST)
	public String demarrer (@RequestParam (name="id") Long id, RedirectAttributes ra)
	{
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
		return "redirect:edit?id="+id;
	}

	// annuler un stage en attente ou en cours
	@RequestMapping (value="/annuler", method=RequestMethod.POST)
	public String annuler (@RequestParam (name="id") Long id, RedirectAttributes ra)
	{
		try
		{
			stageService.annulerStage(id);
			ra.addFlashAttribute("message", "Le stage est annulé.");
		}
		catch (WorkflowException e)
		{
			ra.addFlashAttribute("erreurWorkflow", e.getMessage());
		}
		return "redirect:edit?id="+id;
	}

	// supprimer un stage puis revenir à la même page de la liste
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (Long id, int page, String motCle, String statut, Long idEntreprise,
			String dateDu, String dateAu, RedirectAttributes ra)
	{
		// garder la page et les filtres dans l'URL (les valeurs sont encodées)
		ra.addAttribute("page", page);
		ra.addAttribute("motCle", motCle);
		ra.addAttribute("statut", statut);
		ra.addAttribute("idEntreprise", idEntreprise);
		ra.addAttribute("dateDu", dateDu);
		ra.addAttribute("dateAu", dateAu);
		Stage s = stageService.getStage(id);
		// un stage qui a déjà un suivi (réunions, observations, étapes, livrables) n'est pas supprimé
		if (s != null && (!s.getReunions().isEmpty() || !s.getObservations().isEmpty()
				|| !s.getEtapes().isEmpty() || !s.getLivrables().isEmpty()))
		{
			ra.addAttribute("erreur", "suivi");
			return "redirect:index";
		}
		stageService.supprimerStage(id);
		return "redirect:index";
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

	// vérifications qui concernent plusieurs champs ou d'autres stages
	private void verifierStage (Stage stage, BindingResult bindingResult)
	{
		if (stage.getDateDebut() != null && stage.getDateFin() != null
				&& stage.getDateFin().before(stage.getDateDebut()))
			bindingResult.rejectValue("dateFin", "ordre", "La date de fin doit être après la date de début");
		// un étudiant n'a qu'un seul stage
		if (stage.getEtudiant() != null)
		{
			Stage autre = stageService.getStageParEtudiant(stage.getEtudiant().getId());
			if (autre != null && !autre.getId().equals(stage.getId()))
				bindingResult.rejectValue("etudiant", "existe", "Cet étudiant a déjà un stage");
		}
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
