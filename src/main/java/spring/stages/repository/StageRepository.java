package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long>
{
	// Retourner la page des stages dont le sujet contient le mot clé.
	Page<Stage> findBySujetLike(String mc, Pageable pageable);

	// Retourner les stages correspondant au sujet et au statut.
	Page<Stage> findBySujetLikeAndStatut(String mc, String statut, Pageable pageable);

	// Retourner les stages ayant un statut donné.
	List<Stage> findByStatut(String statut);

	// Compter les stages ayant un statut donné.
	long countByStatut(String statut);

	// Retourner les stages accueillis par une entreprise.
	List<Stage> findByEntreprise(Entreprise entreprise);

	// Compter les stages accueillis par une entreprise.
	long countByEntreprise(Entreprise entreprise);

	// Compter les stages accueillis par une entreprise ayant ce nom.
	long countByEntrepriseNom(String nomEntreprise);

	// Retourner le stage associé à un étudiant.
	Stage findByEtudiant(Etudiant etudiant);
}
