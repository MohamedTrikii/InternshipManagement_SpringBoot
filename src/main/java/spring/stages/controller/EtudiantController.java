package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;

@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/admin/etudiant") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ADMIN"})
public class EtudiantController
{
	@Autowired // pour l'injection de dépendances
	private IEtudiantService etudiantService;

	@Autowired
	private IEnseignantService enseignantService;

	@Autowired
	private IPersonneService personneService;

	// nom logique pour accéder à l'action "index" ou méthode "index"
	@RequestMapping (value = "/index")
	public String index (Model model,
			// paramètre pour le numéro de la page (1 par défaut)
			@RequestParam (name="page" , defaultValue ="1") int p,
			// paramètre "motCle"
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "niveau" : Tous ou l'un des niveaux existants
			@RequestParam (name="niveau", defaultValue="Tous") String niveau,
			// paramètre "encadrement" : Tous, Affectes ou NonAffectes
			@RequestParam (name="encadrement", defaultValue="Tous") String encadrement)
	{
		// la première page porte le numéro 1 à l'affichage, mais 0 pour Spring Data (d'où "p - 1")
		if (p < 1)
			p = 1;
		// récupérer la page numero "p" (de taille 6) des étudiants selon les filtres choisis
		Page <Etudiant> pg = etudiantService.filtrerEtudiants(mc, niveau, encadrement, p - 1, 6);
		// page devenue vide (après une suppression par exemple) : revenir à la dernière page
		if (p > pg.getTotalPages() && pg.getTotalPages() > 0)
		{
			p = pg.getTotalPages();
			pg = etudiantService.filtrerEtudiants(mc, niveau, encadrement, p - 1, 6);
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
		// placer la page des étudiants dans le "Model" comme un attribut
		model.addAttribute("pageEtudiants", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
		// retourner les filtres choisis
		model.addAttribute("niveau", niveau);
		model.addAttribute("encadrement", encadrement);
		// placer la liste des niveaux du "select" dans le "Model"
		model.addAttribute("niveaux", etudiantService.listerNiveaux());
		// retourner le nom de la vue WEB à afficher
		return "etudiants";
	}

	// afficher le formulaire de saisie d'un nouvel étudiant
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formEtudiant (Model model)
	{
		// placer un objet de type "Etudiant" dans le modèle
		model.addAttribute("etudiant", new Etudiant());
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formEtudiant";
	}

	// enregistrer le nouvel étudiant
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, @Valid Etudiant etudiant, BindingResult bindingResult)
	{
		// deux étudiants ne peuvent pas avoir le même matricule
		if (etudiant.getMatricule() != null && etudiantService.matriculeExiste(etudiant.getMatricule()))
			bindingResult.rejectValue("matricule", "existe", "Ce matricule est déjà utilisé");
		// le login et le mot de passe sont donnés par l'administrateur, et le login doit être libre
		if (etudiant.getUsername() == null)
			bindingResult.rejectValue("username", "vide", "Le login est obligatoire");
		else if (personneService.loginExiste(etudiant.getUsername()))
			bindingResult.rejectValue("username", "existe", "Ce login est déjà utilisé");
		if (etudiant.getPassword() == null)
			bindingResult.rejectValue("password", "vide", "Le mot de passe est obligatoire");
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formEtudiant";
		// sinon : enregistrer l'étudiant et son compte dans la BD
		etudiantService.ajouterEtudiant(etudiant);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEtudiant";
	}

	// afficher le formulaire de modification d'un étudiant
	@RequestMapping (value="/edit", method=RequestMethod.GET)
	public String edit (Model model, @RequestParam (name="id") Long id)
	{
		// récupérer l'étudiant ayant l'id spécifié
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null)
			return "redirect:index";
		// placer l'étudiant trouvé dans le modèle
		model.addAttribute("etudiant", e);
		// rediriger l'affichage vers la vue "editEtudiant"
		return "editEtudiant";
	}

	// enregistrer les modifications d'un étudiant
	@RequestMapping (value="/update", method=RequestMethod.POST)
	public String update (Model model, @Valid Etudiant etudiant, BindingResult bindingResult)
	{
		Etudiant existant = etudiantService.getEtudiant(etudiant.getId());
		// supprimé entre-temps (dans un autre onglet par exemple)
		if (existant == null)
			return "redirect:index?erreur=introuvable";
		// le nouveau matricule ne doit pas être celui d'un autre étudiant
		if (etudiant.getMatricule() != null && !etudiant.getMatricule().equals(existant.getMatricule())
				&& etudiantService.matriculeExiste(etudiant.getMatricule()))
			bindingResult.rejectValue("matricule", "existe", "Ce matricule est déjà utilisé");
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "editEtudiant";
		// enregistrer les modifications dans la BD
		etudiantService.modifierEtudiant(etudiant);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEtudiant";
	}

	// afficher le formulaire d'affectation d'un enseignant encadrant à un étudiant
	@RequestMapping (value="/affectation", method=RequestMethod.GET)
	public String affectation (Model model, @RequestParam (name="id") Long id)
	{
		// récupérer l'étudiant ayant l'id spécifié
		Etudiant e = etudiantService.getEtudiant(id);
		if (e == null)
			return "redirect:index";
		model.addAttribute("etudiant", e);
		// placer la liste des enseignants dans le "Model" (pour le composant "select")
		model.addAttribute("enseignants", enseignantService.listerEnseignants());
		return "affectation";
	}

	// enregistrer l'affectation (ou le changement) de l'encadrant
	@RequestMapping (value="/affecter", method=RequestMethod.POST)
	public String affecter (Model model, Etudiant etudiant)
	{
		// supprimé entre-temps (dans un autre onglet par exemple)
		if (etudiantService.getEtudiant(etudiant.getId()) == null)
			return "redirect:index?erreur=introuvable";
		// l'objet reçu du formulaire contient l'id de l'étudiant et l'enseignant choisi dans le "select"
		// (null si l'option "Non affecté" est choisie)
		Long idEnseignant = etudiant.getEncadrant() == null ? null : etudiant.getEncadrant().getId();
		etudiantService.affecterEncadrant(etudiant.getId(), idEnseignant);
		// rediriger vers la vue "etudiants.html"
		return "redirect:index";
	}

	// supprimer un étudiant puis revenir à la même page de la liste
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (Long id, int page, String motCle, String niveau, String encadrement, RedirectAttributes ra)
	{
		// garder la page et les filtres dans l'URL (les valeurs sont encodées)
		ra.addAttribute("page", page);
		ra.addAttribute("motCle", motCle);
		ra.addAttribute("niveau", niveau);
		ra.addAttribute("encadrement", encadrement);
		Etudiant e = etudiantService.getEtudiant(id);
		// un étudiant qui a un stage ne peut pas être supprimé (clé étrangère dans la table "stage")
		if (e != null && e.getStage() != null)
		{
			ra.addAttribute("erreur", "stage");
			return "redirect:index";
		}
		etudiantService.supprimerEtudiant(id);
		return "redirect:index";
	}
}
