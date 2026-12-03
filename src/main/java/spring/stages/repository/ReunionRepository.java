package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;
import spring.stages.model.Stage;

public interface ReunionRepository extends JpaRepository<Reunion, Long>
{
	// Retourner les réunions d'un stage.
	List<Reunion> findByStage(Stage stage);

	// Compter les réunions d'un stage.
	long countByStage(Stage stage);
}
