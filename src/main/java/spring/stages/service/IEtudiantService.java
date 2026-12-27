package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Etudiant;

public interface IEtudiantService
{
	// ajouter un étudiant : sans login choisi, son compte est calculé à partir de l'email
	Etudiant ajouterEtudiant(Etudiant e);
	// vérifier si un étudiant possède déjà ce matricule
	boolean matriculeExiste(String matricule);
	Etudiant modifierEtudiant(Etudiant e);
	void supprimerEtudiant(Long id);
	// retourner l'étudiant ayant l'id spécifié (null s'il n'existe pas)
	Etudiant getEtudiant(Long id);
	List<Etudiant> listerEtudiants();
	// retourner la page numéro "page" des étudiants dont le nom contient le mot clé "mc"
	Page<Etudiant> chercherEtudiants(String mc, int page, int taille);
	// affecter un enseignant encadrant à un étudiant (idEnseignant null : retirer l'encadrant)
	Etudiant affecterEncadrant(Long idEtudiant, Long idEnseignant);
	// retourner les étudiants encadrés par un enseignant
	List<Etudiant> listerEtudiantsParEncadrant(Long idEnseignant);
	// retourner les étudiants qui n'ont pas encore d'encadrant
	List<Etudiant> listerEtudiantsSansEncadrant();

	// retourner la page des étudiants selon le nom, le niveau et l'encadrement
	// ("Tous" pour ne pas filtrer ; encadrement : "Affectes" ou "NonAffectes")
	Page<Etudiant> filtrerEtudiants(String mc, String niveau, String encadrement, int page, int taille);
	// retourner les étudiants d'un encadrant selon le nom et le statut du stage ("Tous", "SansStage" ou un statut)
	List<Etudiant> filtrerEtudiantsParEncadrant(Long idEnseignant, String mc, String statut);
	// retourner les niveaux existants (sans doublons)
	List<String> listerNiveaux();
}
