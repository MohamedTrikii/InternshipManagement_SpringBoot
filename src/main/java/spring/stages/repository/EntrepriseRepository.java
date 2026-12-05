package spring.stages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long>
{
	Page<Entreprise> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	Page<Entreprise> findByNomLike(String nom, Pageable pageable);

	Page<Entreprise> findBySecteur(String secteur, Pageable pageable);

	long countBySecteur(String secteur);
}
