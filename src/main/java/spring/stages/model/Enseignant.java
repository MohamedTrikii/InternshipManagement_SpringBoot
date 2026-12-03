package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Enseignant extends Personne
{
	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String grade;

	@Column(length = 50)
	@NotNull
	@Size(max = 50)
	private String departement;

	// les étudiants encadrés (relation maintenue par l'entité "Etudiant")
	@OneToMany (mappedBy = "encadrant")
	private Collection <Etudiant> etudiants = new ArrayList<Etudiant>();

	public Enseignant() {
		super();
	}

	public Enseignant(String nom, String prenom, String email, String telephone,
			String grade, String departement) {
		super(nom, prenom, email, telephone);
		this.grade = grade;
		this.departement = departement;
	}

	public Enseignant(String nom, String prenom, String email, String telephone,
			String grade, String departement, Collection<Etudiant> etudiants) {
		this(nom, prenom, email, telephone, grade, departement);
		this.etudiants = etudiants;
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
		return "Enseignant [id=" + id + ", nom=" + nom + ", prenom=" + prenom
				+ ", email=" + email + ", telephone=" + telephone
				+ ", grade=" + grade + ", departement=" + departement
				+ ", nombreEtudiants=" + (etudiants == null ? 0 : etudiants.size()) + "]";
	}
}
