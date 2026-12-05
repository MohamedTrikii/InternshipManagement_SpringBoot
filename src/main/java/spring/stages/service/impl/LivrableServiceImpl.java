package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Livrable;
import spring.stages.repository.LivrableRepository;
import spring.stages.service.ILivrableService;

@Service
public class LivrableServiceImpl implements ILivrableService
{
	@Autowired
	private LivrableRepository livrableRepository;

	@Override
	public Livrable deposerLivrable(Livrable l) {
		return livrableRepository.save(l);
	}

	@Override
	public void supprimerLivrable(Long id) {
		livrableRepository.deleteById(id);
	}

	@Override
	public Livrable getLivrable(Long id) {
		return livrableRepository.findById(id).orElse(null);
	}

	@Override
	public List<Livrable> listerLivrablesParStage(Long idStage) {
		return livrableRepository.findByStage_IdOrderByDateDepotAsc(idStage);
	}
}
