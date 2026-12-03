package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long>
{
	// Retourner la page des étudiants dont le nom contient le mot clé.
	Page<Etudiant> findByNomLike(String mc, Pageable pageable);

	// Retourner les étudiants encadrés par un enseignant.
	List<Etudiant> findByEncadrant(Enseignant encadrant);

	// Retourner les étudiants qui n'ont pas encore d'encadrant.
	List<Etudiant> findByEncadrantIsNull();

	// Compter les étudiants qui n'ont pas encore d'encadrant.
	long countByEncadrantIsNull();

	// Retourner un étudiant selon son matricule.
	Etudiant findByMatricule(String matricule);
}
