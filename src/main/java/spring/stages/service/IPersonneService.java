package spring.stages.service;

import spring.stages.model.Personne;

public interface IPersonneService
{
	// retourner la personne ayant le login spécifié (null si elle n'existe pas)
	Personne getPersonne(String username);
	// vérifier si un login est déjà utilisé
	boolean loginExiste(String username);
	// ajouter l'administrateur (admin / admin)
	Personne ajouterAdmin();
	// compléter le compte d'une nouvelle personne avant son enregistrement
	void preparerCompte(Personne p, String role);
	// reprendre le compte enregistré avant une modification (il n'est pas dans le formulaire)
	void conserverCompte(Personne p);
}
