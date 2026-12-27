package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long>
{
	// rechercher les entreprises dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Entreprise> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// rechercher les entreprises dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Entreprise> findByNomLike(String nom, Pageable pageable);

	// rechercher les entreprises appartenant à un secteur donné (avec pagination)
	Page<Entreprise> findBySecteur(String secteur, Pageable pageable);

	// compter le nombre d'entreprises d'un secteur donné
	long countBySecteur(String secteur);

	// filtrer les entreprises par nom, secteur ("Tous" pour ne pas filtrer)
	// et accueil de stagiaires ("Tous", "AvecStages" ou "SansStages")
	@Query("SELECT e FROM Entreprise e WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) "
			+ "AND (:secteur = 'Tous' OR e.secteur = :secteur) "
			+ "AND (:accueil = 'Tous' "
			+ "OR (:accueil = 'AvecStages' AND e.stages IS NOT EMPTY) "
			+ "OR (:accueil = 'SansStages' AND e.stages IS EMPTY))")
	Page<Entreprise> filtrer(@Param("mc") String mc, @Param("secteur") String secteur,
			@Param("accueil") String accueil, Pageable pageable);

	// lister les secteurs existants, sans doublons (pour la liste déroulante du filtre)
	@Query("SELECT DISTINCT e.secteur FROM Entreprise e WHERE e.secteur <> '' ORDER BY e.secteur")
	List<String> listerSecteurs();
}
