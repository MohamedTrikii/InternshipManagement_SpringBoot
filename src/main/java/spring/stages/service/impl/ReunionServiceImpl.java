package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Reunion;
import spring.stages.repository.ReunionRepository;
import spring.stages.service.IReunionService;

@Service
public class ReunionServiceImpl implements IReunionService
{
	@Autowired
	private ReunionRepository reunionRepository;

	@Override
	public Reunion ajouterReunion(Reunion r) {
		return reunionRepository.save(r);
	}

	@Override
	public Reunion modifierReunion(Reunion r) {
		return reunionRepository.save(r);
	}

	@Override
	public void supprimerReunion(Long id) {
		reunionRepository.deleteById(id);
	}

	@Override
	public Reunion getReunion(Long id) {
		return reunionRepository.findById(id).orElse(null);
	}

	@Override
	public List<Reunion> listerReunionsParStage(Long idStage) {
		return reunionRepository.findByStage_IdOrderByDateReunionAsc(idStage);
	}
}
