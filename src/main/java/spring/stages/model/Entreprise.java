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

	@NotNull // interdire une valeur null
	@Size(min=2, max=50) // spécifier la taille acceptée
	@Column(length = 50)
	private String nom;

	@Size(max=100, message="100 caractères au maximum")
	@Column(length = 100)
	private String adresse;

	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	private String secteur;

	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	private String email;

	@Size(max=20, message="20 caractères au maximum")
	@Column(length = 20)
	private String telephone;

	// les stages accueillis (relation maintenue par l'entité "Stage")
	// Choix de cascade : aucune cascade (CascadeType) n'est définie ici car Entreprise est une entité
	// de référence indépendante ; la suppression ou modification d'une entreprise ne doit pas entraîner
	// la suppression automatique de l'historique des stages associés (chaque stage gère son propre cycle de vie).
	@OneToMany (mappedBy = "entreprise")
	private Collection <Stage> stages = new ArrayList<Stage>();

	public Entreprise() {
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
}
