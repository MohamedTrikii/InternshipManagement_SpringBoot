package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.EtapeStage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long>
{
	List<EtapeStage> findByStage_IdOrderByDateDeclarationAsc(Long idStage);
}
