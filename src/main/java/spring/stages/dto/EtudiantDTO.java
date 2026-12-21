package spring.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant un étudiant pour l'API REST (sans exposer les entités JPA)
public class EtudiantDTO
{
	private Long id;

	@NotNull(message = "Le nom est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
	private String nom;

	@NotNull(message = "Le prénom est obligatoire")
	@Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
	private String prenom;

	@Email(message = "L'adresse email est invalide")
	@Size(max = 50, message = "L'email ne doit pas dépasser 50 caractères")
	private String email;

	@Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
	private String telephone;

	@NotNull(message = "Le matricule est obligatoire")
	@Size(min = 3, max = 20, message = "Le matricule doit contenir entre 3 et 20 caractères")
	private String matricule;

	@Size(max = 50, message = "Le niveau ne doit pas dépasser 50 caractères")
	private String niveau;

	// identifiant et nom de l'encadrant (coupe la boucle bidirectionnelle)
	private Long encadrantId;
	private String encadrantNom;

	// identifiant du stage associé (coupe la boucle bidirectionnelle)
	private Long stageId;

	public EtudiantDTO()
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

	public String getNom()
	{
		return nom;
	}

	public void setNom(String nom)
	{
		this.nom = nom;
	}

	public String getPrenom()
	{
		return prenom;
	}

	public void setPrenom(String prenom)
	{
		this.prenom = prenom;
	}

	public String getEmail()
	{
		return email;
	}

	public void setEmail(String email)
	{
		this.email = email;
	}

	public String getTelephone()
	{
		return telephone;
	}

	public void setTelephone(String telephone)
	{
		this.telephone = telephone;
	}

	public String getMatricule()
	{
		return matricule;
	}

	public void setMatricule(String matricule)
	{
		this.matricule = matricule;
	}

	public String getNiveau()
	{
		return niveau;
	}

	public void setNiveau(String niveau)
	{
		this.niveau = niveau;
	}

	public Long getEncadrantId()
	{
		return encadrantId;
	}

	public void setEncadrantId(Long encadrantId)
	{
		this.encadrantId = encadrantId;
	}

	public String getEncadrantNom()
	{
		return encadrantNom;
	}

	public void setEncadrantNom(String encadrantNom)
	{
		this.encadrantNom = encadrantNom;
	}

	public Long getStageId()
	{
		return stageId;
	}

	public void setStageId(Long stageId)
	{
		this.stageId = stageId;
	}
}
