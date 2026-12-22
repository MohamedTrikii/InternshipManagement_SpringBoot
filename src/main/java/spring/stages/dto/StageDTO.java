package spring.stages.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant un stage pour l'API REST (sans exposer les entités JPA)
@Schema(description = "Représentation d'un stage")
public class StageDTO
{
	@Schema(description = "Identifiant unique du stage", example = "10")
	private Long id;

	@Schema(description = "Sujet du stage", example = "Développement d'une API REST Spring Boot")
	@NotNull(message = "Le sujet est obligatoire")
	@Size(min = 3, max = 100, message = "Le sujet doit contenir entre 3 et 100 caractères")
	private String sujet;

	@Schema(description = "Description détaillée du sujet", example = "Conception et réalisation du backend de suivi des stages")
	@Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
	private String description;

	@Schema(description = "Date de début (format yyyy-MM-dd)", example = "2026-02-01")
	@NotNull(message = "La date de début est obligatoire")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateDebut;

	@Schema(description = "Date de fin (format yyyy-MM-dd)", example = "2026-06-30")
	@NotNull(message = "La date de fin est obligatoire")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date dateFin;

	@Schema(description = "Statut du stage (EN_ATTENTE, EN_COURS, TERMINE)", example = "EN_COURS")
	@Size(max = 20, message = "Le statut ne doit pas dépasser 20 caractères")
	private String statut;

	@Schema(description = "Identifiant de l'étudiant stagiaire", example = "1")
	@NotNull(message = "L'identifiant de l'étudiant est obligatoire")
	private Long etudiantId;

	@Schema(description = "Nom complet de l'étudiant", example = "Youssef Ben Ali")
	private String etudiantNom;

	@Schema(description = "Identifiant de l'entreprise d'accueil", example = "1")
	@NotNull(message = "L'identifiant de l'entreprise est obligatoire")
	private Long entrepriseId;

	@Schema(description = "Nom de l'entreprise d'accueil", example = "Vermeg")
	private String entrepriseNom;

	public StageDTO()
	{
		super();
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getSujet()
	{
		return sujet;
	}

	public void setSujet(String sujet)
	{
		this.sujet = sujet;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public Date getDateDebut()
	{
		return dateDebut;
	}

	public void setDateDebut(Date dateDebut)
	{
		this.dateDebut = dateDebut;
	}

	public Date getDateFin()
	{
		return dateFin;
	}

	public void setDateFin(Date dateFin)
	{
		this.dateFin = dateFin;
	}

	public String getStatut()
	{
		return statut;
	}

	public void setStatut(String statut)
	{
		this.statut = statut;
	}

	public Long getEtudiantId()
	{
		return etudiantId;
	}

	public void setEtudiantId(Long etudiantId)
	{
		this.etudiantId = etudiantId;
	}

	public String getEtudiantNom()
	{
		return etudiantNom;
	}

	public void setEtudiantNom(String etudiantNom)
	{
		this.etudiantNom = etudiantNom;
	}

	public Long getEntrepriseId()
	{
		return entrepriseId;
	}

	public void setEntrepriseId(Long entrepriseId)
	{
		this.entrepriseId = entrepriseId;
	}

	public String getEntrepriseNom()
	{
		return entrepriseNom;
	}

	public void setEntrepriseNom(String entrepriseNom)
	{
		this.entrepriseNom = entrepriseNom;
	}
}
