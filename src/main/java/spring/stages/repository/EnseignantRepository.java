package spring.stages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long>
{
	// rechercher les enseignants dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Enseignant> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// rechercher les enseignants dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Enseignant> findByNomLike(String nom, Pageable pageable);

	// rechercher les enseignants appartenant à un département donné (avec pagination)
	Page<Enseignant> findByDepartement(String departement, Pageable pageable);

	// compter le nombre d'enseignants d'un département donné
	long countByDepartement(String departement);
}
