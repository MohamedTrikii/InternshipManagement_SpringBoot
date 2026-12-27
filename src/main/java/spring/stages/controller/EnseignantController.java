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
			// paramètre pour le numéro de la page (0 par défaut)
			@RequestParam (name="page" , defaultValue ="0") int p,
			// paramètre "motCle"
			@RequestParam (name="motCle", defaultValue="") String mc)
	{
		// récupérer la page numero "p" (de taille 6) des enseignants dont le nom contient le mot clé
		Page <Enseignant> pg = enseignantService.chercherEnseignants(mc, p, 6);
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
		// placer la page des enseignants dans le "Model" comme un attribut
		model.addAttribute("pageEnseignants", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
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
	public String delete (Long id, int page, String motCle)
	{
		// détacher les étudiants encadrés : ils n'auront plus d'encadrant
		List <Etudiant> le = etudiantService.listerEtudiantsParEncadrant(id);
		for (Etudiant e : le)
		{
			e.setEncadrant(null);
			etudiantService.modifierEtudiant(e);
		}
		enseignantService.supprimerEnseignant(id);
		return "redirect:index?page="+page+"&motCle="+motCle;
	}
}
