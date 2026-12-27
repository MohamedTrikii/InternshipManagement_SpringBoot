package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Personne;

public interface PersonneRepository extends JpaRepository<Personne, Long>
{
	// retrouver une personne (administrateur, enseignant ou étudiant) avec son login
	Personne findByUsername(String username);

	// vérifier si un login est déjà utilisé
	boolean existsByUsername(String username);
}
