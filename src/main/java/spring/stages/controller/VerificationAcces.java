package spring.stages.controller;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

// Vérifications d'accès communes aux contrôleurs de l'espace enseignant.
// Les prochaines fonctions de vérification sont à ajouter ici.
public class VerificationAcces
{
	// retourner l'id de l'enseignant connecté (null si le profil choisi n'est pas "ENSEIGNANT")
	public static Long getIdEnseignant (HttpSession session)
	{
		if (!"ENSEIGNANT".equals(session.getAttribute("profil")))
			return null;
		return (Long) session.getAttribute("idUtilisateur");
	}

	// vérifier que l'enseignant connecté est l'encadrant de l'étudiant
	public static boolean estEncadrant (HttpSession session, Etudiant e)
	{
		Long idEnseignant = getIdEnseignant(session);
		if (idEnseignant == null || e == null || e.getEncadrant() == null)
			return false;
		return idEnseignant.equals(e.getEncadrant().getId());
	}

	// vérifier que l'enseignant connecté est l'encadrant de l'étudiant du stage
	public static boolean estEncadrant (HttpSession session, Stage s)
	{
		return s != null && estEncadrant(session, s.getEtudiant());
	}
}
