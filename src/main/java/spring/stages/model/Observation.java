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

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	@NotNull
	private java.util.Date dateObservation;

	@Column(length = 500)
	@NotNull
	@Size(max = 500)
	private String contenu;

	@Column(length = 500)
	@Size(max = 500)
	private String recommandation;

	// le stage concerné (clé étrangère "stage_id")
	@ManyToOne
	@NotNull
	private Stage stage;

	public Observation() {
		super();
	}

	public Observation(java.util.Date dateObservation, String contenu,
			String recommandation) {
		super();
		this.dateObservation = dateObservation;
		this.contenu = contenu;
		this.recommandation = recommandation;
	}

	public Observation(java.util.Date dateObservation, String contenu,
			String recommandation, Stage stage) {
		this(dateObservation, contenu, recommandation);
		this.stage = stage;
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

	@Override
	public String toString() {
		return "Observation [id=" + id + ", dateObservation=" + dateObservation
				+ ", contenu=" + contenu + ", recommandation=" + recommandation + "]";
	}
}
