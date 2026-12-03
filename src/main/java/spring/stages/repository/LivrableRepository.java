package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Livrable;
import spring.stages.model.Stage;

public interface LivrableRepository extends JpaRepository<Livrable, Long>
{
	// Retourner les livrables d'un stage.
	List<Livrable> findByStage(Stage stage);

	// Compter les livrables d'un stage.
	long countByStage(Stage stage);
}
