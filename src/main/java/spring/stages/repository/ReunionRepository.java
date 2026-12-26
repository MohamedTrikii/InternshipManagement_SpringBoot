package spring.stages.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long>
{
	// lister les réunions d'un stage triées par date croissante
	List<Reunion> findByStage_IdOrderByDateReunionAsc(Long idStage);

	// rechercher les réunions dont le sujet correspond au motif LIKE donné (avec pagination)
	Page<Reunion> findBySujetLike(String sujet, Pageable pageable);

	// lister les réunions d'un stage triées par date décroissante
	List<Reunion> findByStage_IdOrderByDateReunionDesc(Long stageId);

	// lister les réunions d'un stage comprises entre deux dates, triées par date croissante
	List<Reunion> findByStage_IdAndDateReunionBetweenOrderByDateReunionAsc(
			Long stageId, Date dateDebut, Date dateFin);

	// compter le nombre de réunions d'un stage donné
	long countByStage_Id(Long stageId);
}
