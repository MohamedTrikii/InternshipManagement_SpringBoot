package spring.stages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long>
{
	Page<Enseignant> findByNomContainingIgnoreCase(String nom, Pageable pageable);
}
