package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long>
{
	@Query(value = "SELECT s FROM Stage s WHERE "
			+ "(:mc IS NULL OR LOWER(s.sujet) LIKE LOWER(CONCAT('%', :mc, '%'))) "
			+ "AND (:statut IS NULL OR :statut = 'Tous' OR s.statut = :statut)",
			countQuery = "SELECT COUNT(s) FROM Stage s WHERE "
					+ "(:mc IS NULL OR LOWER(s.sujet) LIKE LOWER(CONCAT('%', :mc, '%'))) "
					+ "AND (:statut IS NULL OR :statut = 'Tous' OR s.statut = :statut)")
	Page<Stage> chercher(@Param("mc") String mc, @Param("statut") String statut, Pageable pageable);

	Stage findByEtudiant_Id(Long idEtudiant);

	@Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
	List<Object[]> compterParStatut();

	@Query("SELECT e.nom, COUNT(s) FROM Stage s LEFT JOIN s.entreprise e GROUP BY e.nom")
	List<Object[]> compterParEntreprise();

	Page<Stage> findBySujetLike(String sujet, Pageable pageable);

	Page<Stage> findBySujetLikeAndStatut(String sujet, String statut, Pageable pageable);

	Page<Stage> findByStatut(String statut, Pageable pageable);

	List<Stage> findByEntreprise_Id(Long entrepriseId);

	long countByStatut(String statut);

	@Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
	List<Object[]> compterStagesParStatut();

	@Query("SELECT e.nom, COUNT(s) FROM Stage s LEFT JOIN s.entreprise e GROUP BY e.nom")
	List<Object[]> compterStagesParEntreprise();
}
