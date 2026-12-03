package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Observation;
import spring.stages.model.Stage;

public interface ObservationRepository extends JpaRepository<Observation, Long>
{
	// Retourner les observations d'un stage.
	List<Observation> findByStage(Stage stage);

	// Compter les observations d'un stage.
	long countByStage(Stage stage);
}
