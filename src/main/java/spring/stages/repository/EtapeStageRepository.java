package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.EtapeStage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long>
{
	// lister les étapes d'un stage triées par date de déclaration croissante
	List<EtapeStage> findByStage_IdOrderByDateDeclarationAsc(Long idStage);

	// rechercher les étapes dont le libellé correspond au motif LIKE donné (avec pagination)
	Page<EtapeStage> findByLibelleLike(String libelle, Pageable pageable);

	// lister les étapes d'un stage filtrées selon leur statut de validation
	List<EtapeStage> findByStage_IdAndValidee(Long stageId, boolean validee);

	// compter le nombre total d'étapes d'un stage donné
	long countByStage_Id(Long stageId);

	// compter le nombre d'étapes selon leur statut de validation
	long countByValidee(boolean validee);
}
