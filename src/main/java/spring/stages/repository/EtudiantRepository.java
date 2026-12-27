package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long>
{
	// rechercher les étudiants dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Etudiant> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// vérifier si un étudiant possède déjà ce matricule
	boolean existsByMatricule(String matricule);

	// lister les étudiants encadrés par un enseignant donné
	List<Etudiant> findByEncadrant_Id(Long idEnseignant);

	// rechercher les étudiants dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Etudiant> findByNomLike(String nom, Pageable pageable);

	// rechercher les étudiants d'un niveau donné (avec pagination)
	Page<Etudiant> findByNiveau(String niveau, Pageable pageable);

	// lister les étudiants qui n'ont pas encore d'enseignant encadrant affecté
	List<Etudiant> findByEncadrantIsNull();

	// compter le nombre d'étudiants sans enseignant encadrant affecté
	long countByEncadrantIsNull();

	// filtrer les étudiants par nom, niveau et encadrement ("Tous", "Affectes" ou "NonAffectes")
	@Query("SELECT e FROM Etudiant e WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) "
			+ "AND (:niveau = 'Tous' OR e.niveau = :niveau) "
			+ "AND (:encadrement = 'Tous' "
			+ "OR (:encadrement = 'Affectes' AND e.encadrant IS NOT NULL) "
			+ "OR (:encadrement = 'NonAffectes' AND e.encadrant IS NULL))")
	Page<Etudiant> filtrer(@Param("mc") String mc, @Param("niveau") String niveau,
			@Param("encadrement") String encadrement, Pageable pageable);

	// filtrer les étudiants d'un encadrant par nom et statut du stage ("Tous", "SansStage" ou un statut)
	@Query("SELECT e FROM Etudiant e LEFT JOIN e.stage s WHERE e.encadrant.id = :idEnseignant "
			+ "AND LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) "
			+ "AND (:statut = 'Tous' OR (:statut = 'SansStage' AND s.id IS NULL) OR s.statut = :statut)")
	List<Etudiant> filtrerParEncadrant(@Param("idEnseignant") Long idEnseignant, @Param("mc") String mc,
			@Param("statut") String statut);

	// lister les niveaux existants, sans doublons (pour la liste déroulante du filtre)
	@Query("SELECT DISTINCT e.niveau FROM Etudiant e WHERE e.niveau <> '' ORDER BY e.niveau")
	List<String> listerNiveaux();
}
