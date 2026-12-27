package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long>
{
	// rechercher les étudiants dont le nom contient la chaîne donnée (insensible à la casse, avec pagination)
	Page<Etudiant> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	// vérifier si un étudiant possède déjà ce matricule
	boolean existsByMatricule(String matricule);

	// lister les étudiants encadrés par un enseignant donné
	List<Etudiant> findByEncadrant_Id(Long idEnseignant);

	// rechercher les étudiants dont le nom correspond au motif LIKE donné (avec pagination)
	Page<Etudiant> findByNomLike(String nom, Pageable pageable);

	// rechercher les étudiants d'un niveau donné (avec pagination)
	Page<Etudiant> findByNiveau(String niveau, Pageable pageable);

	// lister les étudiants qui n'ont pas encore d'enseignant encadrant affecté
	List<Etudiant> findByEncadrantIsNull();

	// compter le nombre d'étudiants sans enseignant encadrant affecté
	long countByEncadrantIsNull();
}
