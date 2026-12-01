package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
public class Enseignant extends Personne
{
	@Column(length = 50)
	private String grade;

	@Column(length = 50)
	private String departement;

	// les étudiants encadrés (relation maintenue par l'entité "Etudiant")
	@OneToMany (mappedBy = "encadrant")
	private Collection <Etudiant> etudiants = new ArrayList<Etudiant>();

	public Enseignant() {
		super();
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
}
