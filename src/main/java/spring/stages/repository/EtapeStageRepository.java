package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.EtapeStage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long>
{
	Page<EtapeStage> findByLibelleLike(String libelle, Pageable pageable);

	List<EtapeStage> findByStage_IdOrderByDateDeclarationAsc(Long stageId);

	List<EtapeStage> findByStage_IdAndValidee(Long stageId, boolean validee);

	long countByStage_Id(Long stageId);

	long countByValidee(boolean validee);
}
