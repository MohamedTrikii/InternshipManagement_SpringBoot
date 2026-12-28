package spring.stages.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import jakarta.servlet.http.HttpSession;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

// Vérifications d'accès communes aux contrôleurs (SSR et REST).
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

	// API REST : vérifier le rôle contenu dans le jeton JWT
	public static boolean aLeRole (Authentication auth, String role)
	{
		return auth != null && auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + role));
	}

	// API REST : vérifier que le jeton JWT a ce rôle et cet id (l'utilisateur ne consulte que ses propres données)
	public static boolean estConnecte (Authentication auth, String role, Long id)
	{
		return aLeRole(auth, role) && id != null && id.equals(auth.getDetails());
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
