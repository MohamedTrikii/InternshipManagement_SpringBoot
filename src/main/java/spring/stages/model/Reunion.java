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

	@NotNull // interdire une valeur null
	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateReunion;

	@NotNull
	@Size(min=3, max=100) // spécifier la taille acceptée
	@Column(length = 100)
	private String sujet;

	@Size(max=500)
	@Column(length = 500)
	private String compteRendu;

	// le stage suivi (clé étrangère "stage_id")
	@ManyToOne
	private Stage stage;

	public Reunion() {
		super();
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
}
