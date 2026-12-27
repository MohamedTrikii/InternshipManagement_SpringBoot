package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.Personne;
import spring.stages.service.IPersonneService;

// Page d'accueil, affichée après l'authentification.
// Les informations de l'utilisateur connecté sont mémorisées dans la session avec trois attributs :
//   "profil"         : "ADMIN", "ENSEIGNANT" ou "ETUDIANT"
//   "idUtilisateur"  : id de la personne connectée
//   "nomUtilisateur" : nom affiché dans le menu
@Controller // pour déclarer un contrôleur
public class AccueilController
{
	@Autowired // pour l'injection de dépendances
	private IPersonneService personneService;

	// afficher la page d'accueil
	@RequestMapping (value = {"/", "/accueil"})
	public String accueil (HttpSession session)
	{
		// récupérer le contexte de sécurité dans la session
		SecurityContext ctx = (SecurityContext) session.getAttribute("SPRING_SECURITY_CONTEXT");
		// récupérer l'utilisateur courant
		Personne p = personneService.getPersonne(ctx.getAuthentication().getName());
		if (p == null)
			// le compte a été supprimé pendant la session
			return "redirect:/logout";

		session.setAttribute("profil", p.getRole());
		session.setAttribute("idUtilisateur", p.getId());
		if (p.getRole().equals("ADMIN"))
			session.setAttribute("nomUtilisateur", "Administrateur");
		else
			session.setAttribute("nomUtilisateur", p.getPrenom() + " " + p.getNom());
		return "accueil";
	}
}
