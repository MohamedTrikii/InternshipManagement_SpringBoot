package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Size;

@Entity
public class Enseignant extends Personne
{
	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	private String grade;

	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	private String departement;

	// les étudiants encadrés (relation maintenue par l'entité "Etudiant")
	@OneToMany (mappedBy = "encadrant")
	private Collection <Etudiant> etudiants = new ArrayList<Etudiant>();

	public Enseignant() {
		super();
	}

	public Enseignant(String nom, String prenom, String email, String telephone, String grade, String departement) {
		super(nom, prenom, email, telephone);
		this.grade = grade;
		this.departement = departement;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public String getDepartement() {
		return departement;
	}

	public void setDepartement(String departement) {
		this.departement = departement;
	}

	public Collection<Etudiant> getEtudiants() {
		return etudiants;
	}

	public void setEtudiants(Collection<Etudiant> etudiants) {
		this.etudiants = etudiants;
	}

	@Override
	public String toString() {
		return "Enseignant [id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + ", telephone="
				+ telephone + ", grade=" + grade + ", departement=" + departement + "]";
	}
}
