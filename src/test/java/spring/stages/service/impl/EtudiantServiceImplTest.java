package spring.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceImplTest
{
	@Mock
	private EtudiantRepository etudiantRepository;

	@Mock
	private EnseignantRepository enseignantRepository;

	@InjectMocks
	private EtudiantServiceImpl service;

	@Test
	void affecterEncadrantAssociePuisEnregistreLesEntites() {
		Etudiant etudiant = new Etudiant();
		Enseignant enseignant = new Enseignant();
		when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
		when(enseignantRepository.findById(2L)).thenReturn(Optional.of(enseignant));
		when(etudiantRepository.save(etudiant)).thenReturn(etudiant);

		Etudiant resultat = service.affecterEncadrant(1L, 2L);

		assertSame(enseignant, etudiant.getEncadrant());
		assertSame(etudiant, resultat);
		verify(etudiantRepository).save(etudiant);
	}
}
