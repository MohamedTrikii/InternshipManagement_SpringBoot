package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long>
{
	// Retourner la page des entreprises dont le nom contient le mot clé.
	Page<Entreprise> findByNomLike(String mc, Pageable pageable);

	// Retourner les entreprises d'un secteur.
	List<Entreprise> findBySecteur(String secteur);
}
