package spring.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class StageServiceImplTest
{
	@Mock
	private StageRepository stageRepository;

	@Mock
	private EtudiantRepository etudiantRepository;

	@InjectMocks
	private StageServiceImpl service;

	@Test
	void compterStagesParStatutConstruitUneMapParStatut() {
		when(stageRepository.compterParStatut()).thenReturn(List.of(
				new Object[] {"EN_ATTENTE", 2L},
				new Object[] {"EN_COURS", 3L}));

		Map<String, Long> resultat = service.compterStagesParStatut();

		assertEquals(Map.of("EN_ATTENTE", 2L, "EN_COURS", 3L), resultat);
	}

	@Test
	void compterEtudiantsSansEncadrantDelegueAuRepositoryEtudiant() {
		when(etudiantRepository.countByEncadrantIsNull()).thenReturn(4L);

		assertEquals(4L, service.compterEtudiantsSansEncadrant());
	}
}
