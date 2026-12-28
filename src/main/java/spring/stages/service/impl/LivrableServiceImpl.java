package spring.stages.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Livrable;
import spring.stages.repository.LivrableRepository;
import spring.stages.service.ILivrableService;
import spring.stages.service.WorkflowException;

@Service
public class LivrableServiceImpl implements ILivrableService
{
	@Autowired
	private LivrableRepository livrableRepository;

	@Override
	public Livrable deposerLivrable(Livrable l) {
		verifierStageOuvert(l);
		return livrableRepository.save(l);
	}

	@Override
	public void supprimerLivrable(Long id) {
		verifierStageOuvert(getLivrable(id));
		livrableRepository.deleteById(id);
	}

	// les livrables d'un stage terminé ou annulé ne changent plus
	private void verifierStageOuvert(Livrable l) {
		if (l != null && l.getStage() != null && l.getStage().estCloture())
			throw new WorkflowException("Le stage est clôturé : les livrables ne peuvent plus être modifiés");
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
