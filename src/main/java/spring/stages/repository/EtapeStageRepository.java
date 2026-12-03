package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.EtapeStage;
import spring.stages.model.Stage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long>
{
	// Retourner les étapes d'un stage.
	List<EtapeStage> findByStage(Stage stage);

	// Retourner les étapes validées ou non validées d'un stage.
	List<EtapeStage> findByStageAndValidee(Stage stage, boolean validee);

	// Compter les étapes d'un stage.
	long countByStage(Stage stage);
}
