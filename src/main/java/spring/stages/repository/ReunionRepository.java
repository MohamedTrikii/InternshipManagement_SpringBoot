package spring.stages.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long>
{
	List<Reunion> findByStage_IdOrderByDateReunionAsc(Long idStage);

	Page<Reunion> findBySujetLike(String sujet, Pageable pageable);

	List<Reunion> findByStage_IdOrderByDateReunionDesc(Long stageId);

	List<Reunion> findByStage_IdAndDateReunionBetweenOrderByDateReunionAsc(
			Long stageId, Date dateDebut, Date dateFin);

	long countByStage_Id(Long stageId);
}
