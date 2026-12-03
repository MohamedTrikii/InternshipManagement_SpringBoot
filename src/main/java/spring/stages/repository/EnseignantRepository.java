package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long>
{
	// Retourner la page des enseignants dont le nom contient le mot clé.
	Page<Enseignant> findByNomLike(String mc, Pageable pageable);

	// Retourner les enseignants d'un département.
	List<Enseignant> findByDepartement(String departement);
}
