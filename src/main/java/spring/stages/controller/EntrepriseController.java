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
			// paramètre pour le numéro de la page (1 par défaut)
			@RequestParam (name="page" , defaultValue ="1") int p,
			// paramètre "motCle"
			@RequestParam (name="motCle", defaultValue="") String mc,
			// paramètre "secteur" : Tous ou l'un des secteurs existants
			@RequestParam (name="secteur", defaultValue="Tous") String secteur,
			// paramètre "accueil" : Tous, AvecStages ou SansStages
			@RequestParam (name="accueil", defaultValue="Tous") String accueil)
	{
		// la première page porte le numéro 1 à l'affichage, mais 0 pour Spring Data (d'où "p - 1")
		if (p < 1)
			p = 1;
		// récupérer la page numero "p" (de taille 6) des entreprises selon les filtres choisis
		Page <Entreprise> pg = entrepriseService.filtrerEntreprises(mc, secteur, accueil, p - 1, 6);
		// page devenue vide (après une suppression par exemple) : revenir à la dernière page
		if (p > pg.getTotalPages() && pg.getTotalPages() > 0)
		{
			p = pg.getTotalPages();
			pg = entrepriseService.filtrerEntreprises(mc, secteur, accueil, p - 1, 6);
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
		// placer la page des entreprises dans le "Model" comme un attribut
		model.addAttribute("pageEntreprises", pg);
		// retourner le numéro de la page courante
		model.addAttribute("pageCourante", p);
		// retourner la valeur du mot clé
		model.addAttribute("motCle", mc);
		// retourner les filtres choisis
		model.addAttribute("secteur", secteur);
		model.addAttribute("accueil", accueil);
		// placer la liste des secteurs du "select" dans le "Model"
		model.addAttribute("secteurs", entrepriseService.listerSecteurs());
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
		// supprimé entre-temps (dans un autre onglet par exemple)
		if (entrepriseService.getEntreprise(entreprise.getId()) == null)
			return "redirect:index?erreur=introuvable";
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
	public String delete (Long id, int page, String motCle, String secteur, String accueil, RedirectAttributes ra)
	{
		// garder la page et les filtres dans l'URL (les valeurs sont encodées)
		ra.addAttribute("page", page);
		ra.addAttribute("motCle", motCle);
		ra.addAttribute("secteur", secteur);
		ra.addAttribute("accueil", accueil);
		Entreprise e = entrepriseService.getEntreprise(id);
		// une entreprise qui accueille des stages ne peut pas être supprimée
		if (e != null && !e.getStages().isEmpty())
		{
			ra.addAttribute("erreur", "stages");
			return "redirect:index";
		}
		entrepriseService.supprimerEntreprise(id);
		return "redirect:index";
	}
}
