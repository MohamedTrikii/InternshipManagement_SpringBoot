package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long>
{
	Page<Stage> findBySujetLike(String sujet, Pageable pageable);

	Page<Stage> findBySujetLikeAndStatut(String sujet, String statut, Pageable pageable);

	Page<Stage> findByStatut(String statut, Pageable pageable);

	Optional<Stage> findByEtudiant_Id(Long etudiantId);

	List<Stage> findByEntreprise_Id(Long entrepriseId);

	long countByStatut(String statut);

	@Query("select s.statut, count(s) from Stage s group by s.statut")
	List<Object[]> compterStagesParStatut();

	@Query("select s.entreprise.nom, count(s) from Stage s group by s.entreprise.nom")
	List<Object[]> compterStagesParEntreprise();
}
