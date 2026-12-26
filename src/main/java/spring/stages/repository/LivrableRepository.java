package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long>
{
	// lister les livrables d'un stage triés par date de dépôt croissante
	List<Livrable> findByStage_IdOrderByDateDepotAsc(Long idStage);

	// rechercher les livrables dont le titre correspond au motif LIKE donné (avec pagination)
	Page<Livrable> findByTitreLike(String titre, Pageable pageable);

	// lister les livrables d'un stage triés par date de dépôt décroissante
	List<Livrable> findByStage_IdOrderByDateDepotDesc(Long stageId);

	// compter le nombre de livrables déposés pour un stage donné
	long countByStage_Id(Long stageId);
}
