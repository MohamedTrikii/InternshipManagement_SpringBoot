package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

// pour déclarer une classe mère (non entité) : attributs communs aux étudiants et aux enseignants
@MappedSuperclass
public class Personne
{
	@Id
	@GeneratedValue
	protected Long id;

	@Column(length = 50)
	protected String nom;

	@Column(length = 50)
	protected String prenom;

	@Column(length = 50)
	protected String email;

	@Column(length = 20)
	protected String telephone;

	public Personne() {
		super();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}
}
