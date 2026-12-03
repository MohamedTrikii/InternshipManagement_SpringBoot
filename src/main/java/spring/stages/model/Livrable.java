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
public class Livrable
{
	@Id
	@GeneratedValue
	private Long id;

	@Column(length = 100)
	@NotNull
	@Size(max = 100)
	private String titre;

	// lien vers le livrable (dépôt Git, Drive, ...)
	@Column(length = 255)
	@NotNull
	@Size(max = 255)
	private String lien;

	@Column(length = 500)
	@NotNull
	@Size(max = 500)
	private String description;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	@NotNull
	private java.util.Date dateDepot;

	// le stage concerné (clé étrangère "stage_id")
	@ManyToOne
	@NotNull
	private Stage stage;

	public Livrable() {
		super();
	}

	public Livrable(String titre, String lien, String description,
			java.util.Date dateDepot) {
		super();
		this.titre = titre;
		this.lien = lien;
		this.description = description;
		this.dateDepot = dateDepot;
	}

	public Livrable(String titre, String lien, String description,
			java.util.Date dateDepot, Stage stage) {
		this(titre, lien, description, dateDepot);
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getLien() {
		return lien;
	}

	public void setLien(String lien) {
		this.lien = lien;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public java.util.Date getDateDepot() {
		return dateDepot;
	}

	public void setDateDepot(java.util.Date dateDepot) {
		this.dateDepot = dateDepot;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	@Override
	public String toString() {
		return "Livrable [id=" + id + ", titre=" + titre + ", lien=" + lien
				+ ", description=" + description + ", dateDepot=" + dateDepot + "]";
	}
}
