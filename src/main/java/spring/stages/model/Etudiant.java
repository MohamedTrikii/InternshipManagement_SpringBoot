package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Etudiant extends Personne
{
	@NotNull
	@Size(min=3, max=20)
	@Column(length = 20)
	private String matricule;

	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	private String niveau;

	// l'enseignant encadrant affecté par l'administrateur (clé étrangère "encadrant_id")
	@ManyToOne
	private Enseignant encadrant;

	// le stage de l'étudiant (relation maintenue par l'entité "Stage")
	@OneToOne (mappedBy = "etudiant")
	private Stage stage;

	public Etudiant() {
		super();
	}

	public Etudiant(String nom, String prenom, String email, String telephone, String matricule, String niveau) {
		super(nom, prenom, email, telephone);
		this.matricule = matricule;
		this.niveau = niveau;
	}

	public String getMatricule() {
		return matricule;
	}

	public void setMatricule(String matricule) {
		this.matricule = matricule;
	}

	public String getNiveau() {
		return niveau;
	}

	public void setNiveau(String niveau) {
		this.niveau = niveau;
	}

	public Enseignant getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(Enseignant encadrant) {
		this.encadrant = encadrant;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	@Override
	public String toString() {
		return "Etudiant [id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + ", telephone="
				+ telephone + ", matricule=" + matricule + ", niveau=" + niveau + "]";
	}
}
