package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long>
{
	// lister les observations d'un stage triées par date croissante
	List<Observation> findByStage_IdOrderByDateObservationAsc(Long idStage);

	// rechercher les observations dont le contenu correspond au motif LIKE donné (avec pagination)
	Page<Observation> findByContenuLike(String contenu, Pageable pageable);

	// lister les observations d'un stage triées par date décroissante
	List<Observation> findByStage_IdOrderByDateObservationDesc(Long stageId);

	// compter le nombre d'observations enregistrées pour un stage donné
	long countByStage_Id(Long stageId);
}
