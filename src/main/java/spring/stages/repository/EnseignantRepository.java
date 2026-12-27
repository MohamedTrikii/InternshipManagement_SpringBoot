package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long>
{
	// rechercher les enseignants dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Enseignant> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// rechercher les enseignants dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Enseignant> findByNomLike(String nom, Pageable pageable);

	// rechercher les enseignants appartenant à un département donné (avec pagination)
	Page<Enseignant> findByDepartement(String departement, Pageable pageable);

	// compter le nombre d'enseignants d'un département donné
	long countByDepartement(String departement);

	// filtrer les enseignants par nom, département, grade ("Tous" pour ne pas filtrer)
	// et encadrement ("Tous", "AvecEtudiants" ou "SansEtudiants")
	@Query("SELECT e FROM Enseignant e WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) "
			+ "AND (:departement = 'Tous' OR e.departement = :departement) "
			+ "AND (:grade = 'Tous' OR e.grade = :grade) "
			+ "AND (:encadrement = 'Tous' "
			+ "OR (:encadrement = 'AvecEtudiants' AND e.etudiants IS NOT EMPTY) "
			+ "OR (:encadrement = 'SansEtudiants' AND e.etudiants IS EMPTY))")
	Page<Enseignant> filtrer(@Param("mc") String mc, @Param("departement") String departement,
			@Param("grade") String grade, @Param("encadrement") String encadrement, Pageable pageable);

	// lister les départements existants, sans doublons (pour la liste déroulante du filtre)
	@Query("SELECT DISTINCT e.departement FROM Enseignant e WHERE e.departement <> '' ORDER BY e.departement")
	List<String> listerDepartements();

	// lister les grades existants, sans doublons (pour la liste déroulante du filtre)
	@Query("SELECT DISTINCT e.grade FROM Enseignant e WHERE e.grade <> '' ORDER BY e.grade")
	List<String> listerGrades();
}
