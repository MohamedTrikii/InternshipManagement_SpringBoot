package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;

// Page d'accueil : choix du profil (administrateur, un enseignant ou un étudiant).
// Le profil choisi est mémorisé dans la session avec trois attributs :
//   "profil"         : "ADMIN", "ENSEIGNANT" ou "ETUDIANT"
//   "idUtilisateur"  : id de l'enseignant ou de l'étudiant (null pour l'administrateur)
//   "nomUtilisateur" : nom affiché dans le menu
@Controller // pour déclarer un contrôleur
public class AccueilController
{
	@Autowired // pour l'injection de dépendances
	private IEnseignantService enseignantService;

	@Autowired
	private IEtudiantService etudiantService;

	// afficher la page d'accueil
	@RequestMapping (value = "/")
	public String accueil (Model model)
	{
		// placer les listes des enseignants et des étudiants dans le "Model" (pour les "select")
		model.addAttribute("enseignants", enseignantService.listerEnseignants());
		model.addAttribute("etudiants", etudiantService.listerEtudiants());
		return "accueil";
	}

	// mémoriser le profil choisi dans la session
	@RequestMapping (value = "/choisirProfil", method = RequestMethod.POST)
	public String choisirProfil (HttpSession session,
			// paramètre "profil" : ADMIN, ENSEIGNANT ou ETUDIANT
			@RequestParam (name = "profil") String profil,
			// paramètre "id" : id de l'enseignant ou de l'étudiant choisi
			@RequestParam (name = "id", required = false) Long id)
	{
		if (profil.equals("ADMIN"))
		{
			session.setAttribute("profil", "ADMIN");
			session.setAttribute("idUtilisateur", null);
			session.setAttribute("nomUtilisateur", "Administrateur");
		}
		else if (profil.equals("ENSEIGNANT") && id != null)
		{
			Enseignant e = enseignantService.getEnseignant(id);
			if (e != null)
			{
				session.setAttribute("profil", "ENSEIGNANT");
				session.setAttribute("idUtilisateur", e.getId());
				session.setAttribute("nomUtilisateur", e.getPrenom() + " " + e.getNom());
			}
		}
		else if (profil.equals("ETUDIANT") && id != null)
		{
			Etudiant e = etudiantService.getEtudiant(id);
			if (e != null)
			{
				session.setAttribute("profil", "ETUDIANT");
				session.setAttribute("idUtilisateur", e.getId());
				session.setAttribute("nomUtilisateur", e.getPrenom() + " " + e.getNom());
			}
		}
		return "redirect:/";
	}

	// oublier le profil pour pouvoir en choisir un autre
	@RequestMapping (value = "/deconnexion")
	public String deconnexion (HttpSession session)
	{
		session.invalidate();
		return "redirect:/";
	}
}
