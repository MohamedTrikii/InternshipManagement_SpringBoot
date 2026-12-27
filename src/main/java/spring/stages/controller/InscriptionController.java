package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.validation.Valid;
import spring.stages.model.Etudiant;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IPersonneService;

// Inscription d'un nouvel étudiant depuis la page d'authentification.
// Cette page est publique : elle ne crée que des comptes ayant le rôle ETUDIANT.
@Controller // pour déclarer un contrôleur
@RequestMapping (value = "/inscription")
public class InscriptionController
{
	@Autowired // pour l'injection de dépendances
	private IEtudiantService etudiantService;

	@Autowired
	private IPersonneService personneService;

	// afficher le formulaire d'inscription
	@RequestMapping (method=RequestMethod.GET)
	public String formInscription (Model model)
	{
		model.addAttribute("etudiant", new Etudiant());
		return "formInscription";
	}

	// enregistrer l'étudiant et son compte
	@RequestMapping (method=RequestMethod.POST)
	public String inscrire (Model model, @Valid Etudiant etudiant, BindingResult bindingResult)
	{
		if (etudiant.getMatricule() != null && etudiantService.matriculeExiste(etudiant.getMatricule()))
			bindingResult.rejectValue("matricule", "existe",
					"Ce matricule est déjà enregistré : demandez votre login à l'administrateur");
		if (etudiant.getUsername() == null)
			bindingResult.rejectValue("username", "vide", "Le login est obligatoire");
		else if (personneService.loginExiste(etudiant.getUsername()))
			bindingResult.rejectValue("username", "existe", "Ce login est déjà utilisé");
		if (etudiant.getPassword() == null)
			bindingResult.rejectValue("password", "vide", "Le mot de passe est obligatoire");
		if (bindingResult.hasErrors())
			// en cas d'erreurs de validation
			return "formInscription";

		// ne reprendre que les champs du formulaire : un "id" ajouté à la requête
		// remplacerait un étudiant existant
		Etudiant nouveau = new Etudiant(etudiant.getNom(), etudiant.getPrenom(), etudiant.getEmail(),
				etudiant.getTelephone(), etudiant.getMatricule(), etudiant.getNiveau());
		nouveau.setUsername(etudiant.getUsername());
		nouveau.setPassword(etudiant.getPassword());
		etudiantService.ajouterEtudiant(nouveau);
		return "redirect:/login?inscription";
	}
}
