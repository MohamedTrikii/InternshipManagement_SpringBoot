package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Enseignant;

public interface IEnseignantService
{
	// ajouter un enseignant : sans login choisi, son compte est calculé à partir de l'email
	Enseignant ajouterEnseignant(Enseignant e);
	Enseignant modifierEnseignant(Enseignant e);
	void supprimerEnseignant(Long id);
	// retourner l'enseignant ayant l'id spécifié (null s'il n'existe pas)
	Enseignant getEnseignant(Long id);
	List<Enseignant> listerEnseignants();
	// retourner la page numéro "page" des enseignants dont le nom contient le mot clé "mc"
	Page<Enseignant> chercherEnseignants(String mc, int page, int taille);

	// retourner la page des enseignants selon le nom, le département, le grade
	// et l'encadrement ("Tous" pour ne pas filtrer ; encadrement : "AvecEtudiants" ou "SansEtudiants")
	Page<Enseignant> filtrerEnseignants(String mc, String departement, String grade, String encadrement,
			int page, int taille);
	// retourner les départements existants (sans doublons)
	List<String> listerDepartements();
	// retourner les grades existants (sans doublons)
	List<String> listerGrades();
}
