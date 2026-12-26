package spring.stages.service.impl;

import java.util.Date;
import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.EtapeStage;
import spring.stages.repository.EtapeStageRepository;
import spring.stages.service.IEtapeStageService;

@Service
public class EtapeStageServiceImpl implements IEtapeStageService
{
	@Autowired
	private EtapeStageRepository etapeStageRepository;

	@Override
	public EtapeStage declarerAvancement(EtapeStage etape) {
		etape.setDateDeclaration(new Date());
		return etapeStageRepository.save(etape);
	}

	@Override
	public EtapeStage validerEtape(Long idEtape) {
		EtapeStage etape = etapeStageRepository.findById(idEtape)
				.orElseThrow(() -> new EntityNotFoundException("Étape introuvable : " + idEtape));
		etape.setValidee(true);
		etape.setDateValidation(new Date());
		return etapeStageRepository.save(etape);
	}

	@Override
	public EtapeStage getEtape(Long id) {
		return etapeStageRepository.findById(id).orElse(null);
	}

	@Override
	public List<EtapeStage> listerEtapesParStage(Long idStage) {
		return etapeStageRepository.findByStage_IdOrderByDateDeclarationAsc(idStage);
	}
}
