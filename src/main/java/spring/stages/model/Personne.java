package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// pour déclarer une classe mère (non entité) : attributs communs aux étudiants et aux enseignants
@MappedSuperclass
public class Personne
{
	@Id
	@GeneratedValue
	protected Long id;

	@NotNull // interdire une valeur null
	@Size(min=2, max=50) // spécifier la taille acceptée
	@Column(length = 50)
	protected String nom;

	@NotNull
	@Size(min=2, max=50)
	@Column(length = 50)
	protected String prenom;

	@Column(length = 50)
	protected String email;

	@Column(length = 20)
	protected String telephone;

	public Personne() {
		super();
	}

	public Personne(String nom, String prenom, String email, String telephone) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.email = email;
		this.telephone = telephone;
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

	@Override
	public String toString() {
		return "Personne [id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + ", telephone="
				+ telephone + "]";
	}
}
