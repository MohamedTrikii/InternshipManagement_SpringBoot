package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long>
{
	Page<Etudiant> findByNomContainingIgnoreCase(String nom, Pageable pageable);

	List<Etudiant> findByEncadrant_Id(Long idEnseignant);

	Page<Etudiant> findByNomLike(String nom, Pageable pageable);

	Page<Etudiant> findByNiveau(String niveau, Pageable pageable);

	List<Etudiant> findByEncadrantIsNull();

	long countByEncadrantIsNull();
}
