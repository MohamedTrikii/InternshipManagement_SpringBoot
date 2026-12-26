package spring.stages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long>
{
	// rechercher les entreprises dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Entreprise> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// rechercher les entreprises dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Entreprise> findByNomLike(String nom, Pageable pageable);

	// rechercher les entreprises appartenant à un secteur donné (avec pagination)
	Page<Entreprise> findBySecteur(String secteur, Pageable pageable);

	// compter le nombre d'entreprises d'un secteur donné
	long countBySecteur(String secteur);
}
