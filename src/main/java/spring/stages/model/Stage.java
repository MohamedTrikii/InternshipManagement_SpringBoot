package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Stage
{
	public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
	public static final String STATUT_EN_COURS = "EN_COURS";
	public static final String STATUT_TERMINE = "TERMINE";

	@Id
	@GeneratedValue
	private Long id;

	@Column(length = 100)
	@NotNull
	@Size(max = 100)
	private String sujet;

	@Column(length = 500)
	@NotNull
	@Size(max = 500)
	private String description;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateDebut;

	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateFin;

	// valeurs possibles : EN_ATTENTE, EN_COURS, TERMINE
	@Column(length = 20)
	@NotNull
	@Size(max = 20)
	@Pattern(regexp = "EN_ATTENTE|EN_COURS|TERMINE")
	private String statut;

	// l'étudiant stagiaire (entité maître : clé étrangère "etudiant_id")
	// PERSIST propage la création du Stage vers un nouvel Étudiant déjà associé,
	// sans REMOVE ni MERGE afin d'éviter la suppression ou la modification accidentelle de l'étudiant.
	@OneToOne(cascade = CascadeType.PERSIST)
	private Etudiant etudiant;

	// l'entreprise d'accueil (clé étrangère "entreprise_id")
	// aucune cascade : Stage dépend de l'entreprise existante et ne doit pas la supprimer.
	@ManyToOne
	private Entreprise entreprise;

	@OneToMany (mappedBy = "stage")
	private Collection <Reunion> reunions = new ArrayList<Reunion>();

	@OneToMany (mappedBy = "stage")
	private Collection <Observation> observations = new ArrayList<Observation>();

	@OneToMany (mappedBy = "stage")
	private Collection <EtapeStage> etapes = new ArrayList<EtapeStage>();

	@OneToMany (mappedBy = "stage")
	private Collection <Livrable> livrables = new ArrayList<Livrable>();

	public Stage() {
		super();
	}

	public Stage(String sujet, String description, java.util.Date dateDebut,
			java.util.Date dateFin, String statut) {
		super();
		this.sujet = sujet;
		this.description = description;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
		this.statut = statut;
	}

	public Stage(String sujet, String description, java.util.Date dateDebut,
			java.util.Date dateFin, String statut, Etudiant etudiant,
			Entreprise entreprise) {
		this(sujet, description, dateDebut, dateFin, statut);
		this.etudiant = etudiant;
		this.entreprise = entreprise;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public java.util.Date getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(java.util.Date dateDebut) {
		this.dateDebut = dateDebut;
	}

	public java.util.Date getDateFin() {
		return dateFin;
	}

	public void setDateFin(java.util.Date dateFin) {
		this.dateFin = dateFin;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut(String statut) {
		this.statut = statut;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(Etudiant etudiant) {
		this.etudiant = etudiant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}

	public Collection<Reunion> getReunions() {
		return reunions;
	}

	public void setReunions(Collection<Reunion> reunions) {
		this.reunions = reunions;
	}

	public Collection<Observation> getObservations() {
		return observations;
	}

	public void setObservations(Collection<Observation> observations) {
		this.observations = observations;
	}

	public Collection<EtapeStage> getEtapes() {
		return etapes;
	}

	public void setEtapes(Collection<EtapeStage> etapes) {
		this.etapes = etapes;
	}

	public Collection<Livrable> getLivrables() {
		return livrables;
	}

	public void setLivrables(Collection<Livrable> livrables) {
		this.livrables = livrables;
	}

	@Override
	public String toString() {
		return "Stage [id=" + id + ", sujet=" + sujet + ", description=" + description
				+ ", dateDebut=" + dateDebut + ", dateFin=" + dateFin
				+ ", statut=" + statut + "]";
	}
}
