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
public class Observation
{
	@Id
	@GeneratedValue
	private Long id;

	@NotNull // interdire une valeur null
	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateObservation;

	@NotNull
	@Size(min=3, max=500) // spécifier la taille acceptée
	@Column(length = 500)
	private String contenu;

	@Size(max=500)
	@Column(length = 500)
	private String recommandation;

	// le stage concerné (clé étrangère "stage_id")
	@ManyToOne
	private Stage stage;

	public Observation() {
		super();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public java.util.Date getDateObservation() {
		return dateObservation;
	}

	public void setDateObservation(java.util.Date dateObservation) {
		this.dateObservation = dateObservation;
	}

	public String getContenu() {
		return contenu;
	}

	public void setContenu(String contenu) {
		this.contenu = contenu;
	}

	public String getRecommandation() {
		return recommandation;
	}

	public void setRecommandation(String recommandation) {
		this.recommandation = recommandation;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
