package spring.stages.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import spring.stages.model.Personne;
import spring.stages.repository.PersonneRepository;
import spring.stages.service.IPersonneService;

@Service
public class PersonneServiceImpl implements IPersonneService
{
	@Autowired
	private PersonneRepository personneRepository;

	@Override
	public Personne getPersonne(String username) {
		return personneRepository.findByUsername(username);
	}

	@Override
	public boolean loginExiste(String username) {
		return personneRepository.existsByUsername(username);
	}

	@Override
	public Personne ajouterAdmin() {
		Personne admin = new Personne("Administrateur", "Principal", null, null);
		admin.setUsername("admin");
		admin.setPassword("admin");
		preparerCompte(admin, "ADMIN");
		return personneRepository.save(admin);
	}

	@Override
	public void preparerCompte(Personne p, String role) {
		p.setRole(role);
		p.setActived(true);
		if (p.getUsername() == null)
		{
			// comme dans l'atelier, le mot de passe initial est le login
			p.setUsername(calculerLogin(p.getEmail(), role));
			p.setPassword(p.getUsername());
		}
		else if (loginExiste(p.getUsername()))
			throw new IllegalArgumentException("Login déjà utilisé : " + p.getUsername());
	}

	@Override
	public void conserverCompte(Personne p) {
		Personne enregistree = personneRepository.findById(p.getId()).orElse(null);
		if (enregistree == null)
			return;
		p.setUsername(enregistree.getUsername());
		p.setPassword(enregistree.getPassword());
		p.setActived(enregistree.isActived());
		p.setRole(enregistree.getRole());
	}

	// login : le début de l'email (mohamed.triki@iit.tn donne mohamed.triki)
	private String calculerLogin(String email, String role) {
		String debut = "";
		if (email != null)
			debut = email.split("@")[0].toLowerCase().replaceAll("[^a-z0-9._-]", "");
		// email absent ou trop court : etudiant, etudiant2, etudiant3...
		if (debut.length() < 3)
			debut = role.toLowerCase();
		// login déjà pris : ajouter un numéro
		String login = debut;
		int numero = 2;
		while (loginExiste(login))
		{
			login = debut + numero;
			numero++;
		}
		return login;
	}
}
