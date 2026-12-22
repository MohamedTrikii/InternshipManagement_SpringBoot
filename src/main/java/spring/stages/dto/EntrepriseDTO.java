package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.Entreprise;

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

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Entreprise en EntrepriseDTO
	public static EntrepriseDTO fromEntity(Entreprise e)
	{
		if (e == null)
			return null;
		EntrepriseDTO dto = new EntrepriseDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setAdresse(e.getAdresse());
		dto.setSecteur(e.getSecteur());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		if (e.getStages() != null)
		{
			dto.setNombreStages(e.getStages().size());
		}
		return dto;
	}

	// Convertir une liste d'entités Entreprise en liste de EntrepriseDTO
	public static List<EntrepriseDTO> fromEntityList(List<Entreprise> entreprises)
	{
		List<EntrepriseDTO> dtos = new ArrayList<EntrepriseDTO>();
		if (entreprises == null)
			return dtos;
		for (Entreprise e : entreprises)
		{
			dtos.add(fromEntity(e));
		}
		return dtos;
	}

	// Convertir un EntrepriseDTO en nouvelle entité Entreprise
	public static Entreprise toEntity(EntrepriseDTO dto)
	{
		if (dto == null)
			return null;
		Entreprise e = new Entreprise();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EntrepriseDTO dto, Entreprise e)
	{
		e.setNom(dto.getNom());
		e.setAdresse(dto.getAdresse());
		e.setSecteur(dto.getSecteur());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
	}
}
