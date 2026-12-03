package spring.stages.model;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class EtapeStage
{
	@Id
	@GeneratedValue
	private Long id;

	@Column(length = 100)
	@NotNull
	@Size(max = 100)
	private String libelle;

	@Column(length = 500)
	@NotNull
	@Size(max = 500)
	private String description;

	// pourcentage d'avancement déclaré par l'étudiant (0 à 100)
	@Min(0)
	@Max(100)
	private int avancement;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	@NotNull
	private java.util.Date dateDeclaration;

	// étape validée par l'enseignant encadrant
	private boolean validee;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateValidation;

	// le stage concerné (clé étrangère "stage_id")
	@ManyToOne
	@NotNull
	private Stage stage;

	public EtapeStage() {
		super();
	}

	public EtapeStage(String libelle, String description, int avancement,
			java.util.Date dateDeclaration, boolean validee,
			java.util.Date dateValidation) {
		super();
		this.libelle = libelle;
		this.description = description;
		this.avancement = avancement;
		this.dateDeclaration = dateDeclaration;
		this.validee = validee;
		this.dateValidation = dateValidation;
	}

	public EtapeStage(String libelle, String description, int avancement,
			java.util.Date dateDeclaration, boolean validee,
			java.util.Date dateValidation, Stage stage) {
		this(libelle, description, avancement, dateDeclaration, validee, dateValidation);
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLibelle() {
		return libelle;
	}

	public void setLibelle(String libelle) {
		this.libelle = libelle;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getAvancement() {
		return avancement;
	}

	public void setAvancement(int avancement) {
		this.avancement = avancement;
	}

	public java.util.Date getDateDeclaration() {
		return dateDeclaration;
	}

	public void setDateDeclaration(java.util.Date dateDeclaration) {
		this.dateDeclaration = dateDeclaration;
	}

	public boolean isValidee() {
		return validee;
	}

	public void setValidee(boolean validee) {
		this.validee = validee;
	}

	public java.util.Date getDateValidation() {
		return dateValidation;
	}

	public void setDateValidation(java.util.Date dateValidation) {
		this.dateValidation = dateValidation;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	@Override
	public String toString() {
		return "EtapeStage [id=" + id + ", libelle=" + libelle
				+ ", description=" + description + ", avancement=" + avancement
				+ ", dateDeclaration=" + dateDeclaration + ", validee=" + validee
				+ ", dateValidation=" + dateValidation + "]";
	}
}
