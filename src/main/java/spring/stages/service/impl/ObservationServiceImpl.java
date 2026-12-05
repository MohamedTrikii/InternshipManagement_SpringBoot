package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Observation;
import spring.stages.repository.ObservationRepository;
import spring.stages.service.IObservationService;

@Service
public class ObservationServiceImpl implements IObservationService
{
	@Autowired
	private ObservationRepository observationRepository;

	@Override
	public Observation ajouterObservation(Observation o) {
		return observationRepository.save(o);
	}

	@Override
	public void supprimerObservation(Long id) {
		observationRepository.deleteById(id);
	}

	@Override
	public Observation getObservation(Long id) {
		return observationRepository.findById(id).orElse(null);
	}

	@Override
	public List<Observation> listerObservationsParStage(Long idStage) {
		return observationRepository.findByStage_IdOrderByDateObservationAsc(idStage);
	}
}
