package spring.stages.controller;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IPersonneService;
import spring.stages.service.IEtudiantService;

@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/admin/enseignant") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ADMIN"})
public class EnseignantController
{
	@Autowired // pour l'injection de dépendances
	private IEnseignantService enseignantService;

	@Autowired
	private IPersonneService personneService;

	@Autowired
	private IEtudiantService etudiantService;

	// nom logique pour accéder à l'action "index" ou méthode "index"
	@RequestMapping (value = "/index")
	public String index (Model model,
			// paramètre pour le numéro de la page (1 par défaut)
			@RequestParam (name="page" , defaultValue ="1") int p,
			// paramètre "motCle"
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "departement" : Tous ou l'un des départements existants
			@RequestParam (name="departement", defaultValue="Tous") String departement,
			// paramètre "grade" : Tous ou l'un des grades existants
			@RequestParam (name="grade", defaultValue="Tous") String grade,
			// paramètre "encadrement" : Tous, AvecEtudiants ou SansEtudiants
			@RequestParam (name="encadrement", defaultValue="Tous") String encadrement)
	{
		// la première page porte le numéro 1 à l'affichage, mais 0 pour Spring Data (d'où "p - 1")
		if (p < 1)
			p = 1;
		// récupérer la page numero "p" (de taille 6) des enseignants selon les filtres choisis
		Page <Enseignant> pg = enseignantService.filtrerEnseignants(mc, departement, grade, encadrement, p - 1, 6);
		// page devenue vide (après une suppression par exemple) : revenir à la dernière page
		if (p > pg.getTotalPages() && pg.getTotalPages() > 0)
		{
			p = pg.getTotalPages();
			pg = enseignantService.filtrerEnseignants(mc, departement, grade, encadrement, p - 1, 6);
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
		// placer la page des enseignants dans le "Model" comme un attribut
		model.addAttribute("pageEnseignants", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
		// retourner les filtres choisis
		model.addAttribute("departement", departement);
		model.addAttribute("grade", grade);
		model.addAttribute("encadrement", encadrement);
		// placer les listes des "select" dans le "Model"
		model.addAttribute("departements", enseignantService.listerDepartements());
		model.addAttribute("grades", enseignantService.listerGrades());
		// retourner le nom de la vue WEB à afficher
		return "enseignants";
	}

	// afficher le formulaire de saisie d'un nouvel enseignant
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formEnseignant (Model model)
	{
		// placer un objet de type "Enseignant" dans le modèle
		model.addAttribute("enseignant", new Enseignant());
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formEnseignant";
	}

	// enregistrer le nouvel enseignant
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, @Valid Enseignant enseignant, BindingResult bindingResult)
	{
		// le login et le mot de passe sont donnés par l'administrateur, et le login doit être libre
		if (enseignant.getUsername() == null)
			bindingResult.rejectValue("username", "vide", "Le login est obligatoire");
		else if (personneService.loginExiste(enseignant.getUsername()))
			bindingResult.rejectValue("username", "existe", "Ce login est déjà utilisé");
		if (enseignant.getPassword() == null)
			bindingResult.rejectValue("password", "vide", "Le mot de passe est obligatoire");
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formEnseignant";
		// sinon : enregistrer l'enseignant dans la BD
		enseignantService.ajouterEnseignant(enseignant);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEnseignant";
	}

	// afficher le formulaire de modification d'un enseignant
	@RequestMapping (value="/edit", method=RequestMethod.GET)
	public String edit (Model model, @RequestParam (name="id") Long id)
	{
		// récupérer l'enseignant ayant l'id spécifié
		Enseignant e = enseignantService.getEnseignant(id);
		if (e == null)
			return "redirect:index";
		// placer l'enseignant trouvé dans le modèle
		model.addAttribute("enseignant", e);
		// rediriger l'affichage vers la vue "editEnseignant"
		return "editEnseignant";
	}

	// enregistrer les modifications d'un enseignant
	@RequestMapping (value="/update", method=RequestMethod.POST)
	public String update (Model model, @Valid Enseignant enseignant, BindingResult bindingResult)
	{
		// supprimé entre-temps (dans un autre onglet par exemple)
		if (enseignantService.getEnseignant(enseignant.getId()) == null)
			return "redirect:index?erreur=introuvable";
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "editEnseignant";
		// enregistrer les modifications dans la BD
		enseignantService.modifierEnseignant(enseignant);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEnseignant";
	}

	// supprimer un enseignant puis revenir à la même page de la liste
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (Long id, int page, String motCle, String departement, String grade,
			String encadrement, RedirectAttributes ra)
	{
		// détacher les étudiants encadrés : ils n'auront plus d'encadrant
		List <Etudiant> le = etudiantService.listerEtudiantsParEncadrant(id);
		for (Etudiant e : le)
		{
			e.setEncadrant(null);
			etudiantService.modifierEtudiant(e);
		}
		enseignantService.supprimerEnseignant(id);
		// garder la page et les filtres dans l'URL (les valeurs sont encodées)
		ra.addAttribute("page", page);
		ra.addAttribute("motCle", motCle);
		ra.addAttribute("departement", departement);
		ra.addAttribute("grade", grade);
		ra.addAttribute("encadrement", encadrement);
		return "redirect:index";
	}
}
