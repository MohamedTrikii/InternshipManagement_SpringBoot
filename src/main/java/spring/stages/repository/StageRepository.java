package spring.stages.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long>
{
	// rechercher les stages par mot-clé sur le sujet et/ou par statut (avec pagination)
	@Query(value = "SELECT s FROM Stage s WHERE "
			+ "(:mc IS NULL OR LOWER(s.sujet) LIKE LOWER(CONCAT('%', :mc, '%'))) "
			+ "AND (:statut IS NULL OR :statut = 'Tous' OR s.statut = :statut)",
			countQuery = "SELECT COUNT(s) FROM Stage s WHERE "
					+ "(:mc IS NULL OR LOWER(s.sujet) LIKE LOWER(CONCAT('%', :mc, '%'))) "
					+ "AND (:statut IS NULL OR :statut = 'Tous' OR s.statut = :statut)")
	Page<Stage> chercher(@Param("mc") String mc, @Param("statut") String statut, Pageable pageable);

	// récupérer le stage associé à un étudiant donné
	Stage findByEtudiant_Id(Long idEtudiant);

	// compter le nombre de stages regroupés par statut
	@Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
	List<Object[]> compterParStatut();

	// compter le nombre de stages regroupés par entreprise d'accueil
	@Query("SELECT e.nom, COUNT(s) FROM Stage s LEFT JOIN s.entreprise e GROUP BY e.nom")
	List<Object[]> compterParEntreprise();

	// rechercher les stages dont le sujet correspond au motif LIKE donné (avec pagination)
	Page<Stage> findBySujetLike(String sujet, Pageable pageable);

	// rechercher les stages selon un motif LIKE sur le sujet et un statut donné (avec pagination)
	Page<Stage> findBySujetLikeAndStatut(String sujet, String statut, Pageable pageable);

	// rechercher les stages par statut (avec pagination)
	Page<Stage> findByStatut(String statut, Pageable pageable);

	// lister les stages en attente à démarrer : date de début arrivée, étudiant et encadrant affectés
	@Query("SELECT s FROM Stage s WHERE s.statut = 'EN_ATTENTE' AND s.dateDebut <= :aujourdhui "
			+ "AND s.etudiant.encadrant IS NOT NULL")
	List<Stage> listerStagesADemarrer(@Param("aujourdhui") Date aujourdhui);

	// lister les stages en cours à terminer : date de fin passée et toutes les étapes validées (au moins une)
	@Query("SELECT s FROM Stage s WHERE s.statut = 'EN_COURS' AND s.dateFin < :aujourdhui "
			+ "AND EXISTS (SELECT e FROM EtapeStage e WHERE e.stage = s) "
			+ "AND NOT EXISTS (SELECT e FROM EtapeStage e WHERE e.stage = s AND e.validee = false)")
	List<Stage> listerStagesATerminer(@Param("aujourdhui") Date aujourdhui);

	// lister les stages accueillis par une entreprise donnée
	List<Stage> findByEntreprise_Id(Long entrepriseId);

	// compter le nombre de stages pour un statut donné
	long countByStatut(String statut);

	// filtrer les stages par sujet, statut, entreprise et date de début
	// (idEntreprise, dateDu et dateAu sont null pour ne pas filtrer ; les deux dates sont incluses)
	@Query("SELECT s FROM Stage s WHERE LOWER(s.sujet) LIKE LOWER(CONCAT('%', :mc, '%')) "
			+ "AND (:statut = 'Tous' OR s.statut = :statut) "
			+ "AND (:idEntreprise IS NULL OR s.entreprise.id = :idEntreprise) "
			+ "AND (:dateDu IS NULL OR s.dateDebut >= :dateDu) "
			+ "AND (:dateAu IS NULL OR s.dateDebut <= :dateAu)")
	Page<Stage> filtrer(@Param("mc") String mc, @Param("statut") String statut,
			@Param("idEntreprise") Long idEntreprise, @Param("dateDu") Date dateDu,
			@Param("dateAu") Date dateAu, Pageable pageable);
}
