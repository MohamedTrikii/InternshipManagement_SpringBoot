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
}
