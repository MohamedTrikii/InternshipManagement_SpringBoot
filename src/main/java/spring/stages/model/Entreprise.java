package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Entreprise
{
	@Id
	@GeneratedValue
	private Long id;

	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String nom;

	@Column(length = 100)
	@NotNull
	@Size(max = 100)
	private String adresse;

	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String secteur;

	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String email;

	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String telephone;

	// les stages accueillis (relation maintenue par l'entité "Stage")
	@OneToMany (mappedBy = "entreprise")
	private Collection <Stage> stages = new ArrayList<Stage>();

	public Entreprise() {
		super();
	}

	public Entreprise(String nom, String adresse, String secteur, String email,
			String telephone) {
		super();
		this.nom = nom;
		this.adresse = adresse;
		this.secteur = secteur;
		this.email = email;
		this.telephone = telephone;
	}

	public Entreprise(String nom, String adresse, String secteur, String email,
			String telephone, Collection<Stage> stages) {
		this(nom, adresse, secteur, email, telephone);
		this.stages = stages;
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

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getSecteur() {
		return secteur;
	}

	public void setSecteur(String secteur) {
		this.secteur = secteur;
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

	public Collection<Stage> getStages() {
		return stages;
	}

	public void setStages(Collection<Stage> stages) {
		this.stages = stages;
	}

	@Override
	public String toString() {
		return "Entreprise [id=" + id + ", nom=" + nom + ", adresse=" + adresse
				+ ", secteur=" + secteur + ", email=" + email
				+ ", telephone=" + telephone
				+ ", nombreStages=" + (stages == null ? 0 : stages.size()) + "]";
	}
}
