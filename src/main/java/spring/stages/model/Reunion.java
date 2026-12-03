package spring.stages.model;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Reunion
{
	@Id
	@GeneratedValue
	private Long id;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	@NotNull
	private java.util.Date dateReunion;

	@Column(length = 100)
	@NotNull
	@Size(max = 100)
	private String sujet;

	@Column(length = 500)
	@NotNull
	@Size(max = 500)
	private String compteRendu;

	// le stage suivi (clé étrangère "stage_id")
	@ManyToOne
	@NotNull
	private Stage stage;

	public Reunion() {
		super();
	}

	public Reunion(java.util.Date dateReunion, String sujet, String compteRendu) {
		super();
		this.dateReunion = dateReunion;
		this.sujet = sujet;
		this.compteRendu = compteRendu;
	}

	public Reunion(java.util.Date dateReunion, String sujet, String compteRendu,
			Stage stage) {
		this(dateReunion, sujet, compteRendu);
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public java.util.Date getDateReunion() {
		return dateReunion;
	}

	public void setDateReunion(java.util.Date dateReunion) {
		this.dateReunion = dateReunion;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getCompteRendu() {
		return compteRendu;
	}

	public void setCompteRendu(String compteRendu) {
		this.compteRendu = compteRendu;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	@Override
	public String toString() {
		return "Reunion [id=" + id + ", dateReunion=" + dateReunion
				+ ", sujet=" + sujet + ", compteRendu=" + compteRendu + "]";
	}
}
