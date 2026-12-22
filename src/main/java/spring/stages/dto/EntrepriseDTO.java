package spring.stages.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO représentant une entreprise d'accueil pour l'API REST
@Schema(description = "Représentation d'une entreprise d'accueil")
public class EntrepriseDTO
{
	@Schema(description = "Identifiant unique de l'entreprise", example = "1")
	private Long id;

	@Schema(description = "Raison sociale / nom de l'entreprise", example = "Vermeg")
	@NotNull(message = "Le nom est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
	private String nom;

	@Schema(description = "Adresse postale", example = "Rue du Lac Biwa, Les Berges du Lac, Tunis")
	@Size(max = 100, message = "L'adresse ne doit pas dépasser 100 caractères")
	private String adresse;

	@Schema(description = "Secteur d'activité", example = "FinTech / Développement logiciel")
	@Size(max = 50, message = "Le secteur ne doit pas dépasser 50 caractères")
	private String secteur;

	@Schema(description = "Email de contact", example = "stages@vermeg.com")
	@Email(message = "L'adresse email est invalide")
	@Size(max = 50, message = "L'email ne doit pas dépasser 50 caractères")
	private String email;

	@Schema(description = "Téléphone de contact", example = "71123456")
	@Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
	private String telephone;

	// nombre de stages accueillis (évite de sérialiser la collection d'entités)
	@Schema(description = "Nombre de stages accueillis par l'entreprise", example = "3")
	private int nombreStages;

	public EntrepriseDTO()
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

	public String getAdresse()
	{
		return adresse;
	}

	public void setAdresse(String adresse)
	{
		this.adresse = adresse;
	}

	public String getSecteur()
	{
		return secteur;
	}

	public void setSecteur(String secteur)
	{
		this.secteur = secteur;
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

	public int getNombreStages()
	{
		return nombreStages;
	}

	public void setNombreStages(int nombreStages)
	{
		this.nombreStages = nombreStages;
	}
}
