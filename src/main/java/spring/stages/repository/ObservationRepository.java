package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long>
{
	List<Observation> findByStage_IdOrderByDateObservationAsc(Long idStage);

	Page<Observation> findByContenuLike(String contenu, Pageable pageable);

	List<Observation> findByStage_IdOrderByDateObservationDesc(Long stageId);

	long countByStage_Id(Long stageId);
}
