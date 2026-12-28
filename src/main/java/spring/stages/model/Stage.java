package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Stage
{
	public static final String EN_ATTENTE = "EN_ATTENTE";
	public static final String EN_COURS = "EN_COURS";
	public static final String TERMINE = "TERMINE";
	public static final String ANNULE = "ANNULE";

	@Id
	@GeneratedValue
	private Long id;

	@NotNull // interdire une valeur null
	@Size(min=3, max=100) // spécifier la taille acceptée
	@Column(length = 100)
	private String sujet;

	@Size(max=500)
	@Column(length = 500)
	private String description;

	@NotNull
	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateDebut;

	@NotNull
	@Temporal(TemporalType.DATE)
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private java.util.Date dateFin;

	// valeurs possibles : EN_ATTENTE, EN_COURS, TERMINE, ANNULE
	// il change seulement avec les actions du workflow (StageServiceImpl : démarrer, prolonger, terminer, annuler)
	@Column(length = 20)
	private String statut;

	// l'étudiant stagiaire (entité maître : clé étrangère "etudiant_id")
	// Choix de cascade : aucune cascade vers Etudiant et Entreprise car ces entités existent indépendamment du stage ;
	// supprimer ou modifier un stage ne doit ni supprimer ni altérer l'étudiant ou l'entreprise associés.
	// facultatif : un stage sans étudiant est "Non affecté"
	@OneToOne
	private Etudiant etudiant;

	// l'entreprise d'accueil (clé étrangère "entreprise_id")
	@NotNull
	@ManyToOne
	private Entreprise entreprise;

	// Choix de cascade : aucune cascade sur les collections (réunions, observations, étapes, livrables) ;
	// le cycle de vie de ces entités de suivi est géré explicitement via leurs services et repositories dédiés,
	// afin d'éviter toute suppression ou persistance en cascade involontaire lors des opérations sur Stage.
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

	// un stage terminé ou annulé est dans un état final
	public boolean estCloture() {
		return TERMINE.equals(statut) || ANNULE.equals(statut);
	}

	// un stage encore en cours alors que sa date de fin (incluse) est passée
	public boolean estEnRetard() {
		if (!EN_COURS.equals(statut) || dateFin == null)
			return false;
		java.util.Date lendemain = new java.util.Date(dateFin.getTime() + 24 * 3600 * 1000L);
		return !lendemain.after(new java.util.Date());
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
}
