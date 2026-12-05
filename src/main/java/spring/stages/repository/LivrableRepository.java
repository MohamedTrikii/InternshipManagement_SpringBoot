package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long>
{
	List<Livrable> findByStage_IdOrderByDateDepotAsc(Long idStage);

	Page<Livrable> findByTitreLike(String titre, Pageable pageable);

	List<Livrable> findByStage_IdOrderByDateDepotDesc(Long stageId);

	long countByStage_Id(Long stageId);
}
