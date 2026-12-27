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

import jakarta.validation.Valid;
import spring.stages.model.Entreprise;
import spring.stages.service.IEntrepriseService;

@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/admin/entreprise") // nom logique dans l'URL pour accéder au contrôleur
@Secured(value = {"ROLE_ADMIN"})
public class EntrepriseController
{
	@Autowired // pour l'injection de dépendances
	private IEntrepriseService entrepriseService;

	// nom logique pour accéder à l'action "index" ou méthode "index"
	@RequestMapping (value = "/index")
	public String index (Model model,
			// paramètre pour le numéro de la page (0 par défaut)
			@RequestParam (name="page" , defaultValue ="0") int p,
			// paramètre "motCle"
			@RequestParam (name="motCle", defaultValue="") String mc)
	{
		// récupérer la page numero "p" (de taille 6) des entreprises dont le nom contient le mot clé
		Page <Entreprise> pg = entrepriseService.chercherEntreprises(mc, p, 6);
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
		// placer la page des entreprises dans le "Model" comme un attribut
		model.addAttribute("pageEntreprises", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
		// retourner le nom de la vue WEB à afficher
		return "entreprises";
	}

	// afficher le formulaire de saisie d'une nouvelle entreprise
	@RequestMapping (value="/form", method=RequestMethod.GET)
	public String formEntreprise (Model model)
	{
		// placer un objet de type "Entreprise" dans le modèle
		model.addAttribute("entreprise", new Entreprise());
		// retourner le nom de la vue WEB à afficher (le formulaire)
		return "formEntreprise";
	}

	// enregistrer la nouvelle entreprise
	@RequestMapping (value="/save", method=RequestMethod.POST)
	public String save (Model model, @Valid Entreprise entreprise, BindingResult bindingResult)
	{
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formEntreprise";
		// sinon : enregistrer l'entreprise dans la BD
		entrepriseService.ajouterEntreprise(entreprise);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEntreprise";
	}

	// afficher le formulaire de modification d'une entreprise
	@RequestMapping (value="/edit", method=RequestMethod.GET)
	public String edit (Model model, @RequestParam (name="id") Long id)
	{
		// récupérer l'entreprise ayant l'id spécifié
		Entreprise e = entrepriseService.getEntreprise(id);
		if (e == null)
			return "redirect:index";
		// placer l'entreprise trouvée dans le modèle
		model.addAttribute("entreprise", e);
		// rediriger l'affichage vers la vue "editEntreprise"
		return "editEntreprise";
	}

	// enregistrer les modifications d'une entreprise
	@RequestMapping (value="/update", method=RequestMethod.POST)
	public String update (Model model, @Valid Entreprise entreprise, BindingResult bindingResult)
	{
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "editEntreprise";
		// enregistrer les modifications dans la BD
		entrepriseService.modifierEntreprise(entreprise);
		// afficher une page pour confirmer l'enregistrement
		return "confirmationEntreprise";
	}

	// supprimer une entreprise puis revenir à la même page de la liste
	@RequestMapping (value="/delete", method=RequestMethod.GET)
	public String delete (Long id, int page, String motCle)
	{
		Entreprise e = entrepriseService.getEntreprise(id);
		// une entreprise qui accueille des stages ne peut pas être supprimée
		if (e != null && !e.getStages().isEmpty())
			return "redirect:index?page="+page+"&motCle="+motCle+"&erreur=stages";
		entrepriseService.supprimerEntreprise(id);
		return "redirect:index?page="+page+"&motCle="+motCle;
	}
}
