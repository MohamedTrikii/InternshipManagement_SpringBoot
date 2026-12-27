package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Entreprise;

public interface IEntrepriseService
{
	Entreprise ajouterEntreprise(Entreprise e);
	Entreprise modifierEntreprise(Entreprise e);
	void supprimerEntreprise(Long id);
	// retourner l'entreprise ayant l'id spécifié (null si elle n'existe pas)
	Entreprise getEntreprise(Long id);
	List<Entreprise> listerEntreprises();
	// retourner la page numéro "page" des entreprises dont le nom contient le mot clé "mc"
	Page<Entreprise> chercherEntreprises(String mc, int page, int taille);

	// retourner la page des entreprises selon le nom, le secteur et l'accueil
	// de stagiaires ("Tous" pour ne pas filtrer ; accueil : "AvecStages" ou "SansStages")
	Page<Entreprise> filtrerEntreprises(String mc, String secteur, String accueil, int page, int taille);
	// retourner les secteurs existants (sans doublons)
	List<String> listerSecteurs();
}
