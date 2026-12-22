package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.Enseignant;

// DTO représentant un enseignant pour l'API REST (sans exposer les entités JPA)
@Schema(description = "Représentation d'un enseignant encadrant")
public class EnseignantDTO
{
	@Schema(description = "Identifiant unique de l'enseignant", example = "2")
	private Long id;

	@Schema(description = "Nom de famille", example = "Trabelsi")
	@NotNull(message = "Le nom est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
	private String nom;

	@Schema(description = "Prénom", example = "Sami")
	@NotNull(message = "Le prénom est obligatoire")
	@Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
	private String prenom;

	@Schema(description = "Adresse email", example = "sami.trabelsi@univ.tn")
	@Email(message = "L'adresse email est invalide")
	@Size(max = 50, message = "L'email ne doit pas dépasser 50 caractères")
	private String email;

	@Schema(description = "Numéro de téléphone", example = "98112233")
	@Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
	private String telephone;

	@Schema(description = "Grade universitaire", example = "Maître Assistant")
	@Size(max = 50, message = "Le grade ne doit pas dépasser 50 caractères")
	private String grade;

	@Schema(description = "Département d'appartenance", example = "Informatique")
	@Size(max = 50, message = "Le département ne doit pas dépasser 50 caractères")
	private String departement;

	// nombre d'étudiants encadrés (évite de sérialiser la collection d'entités)
	@Schema(description = "Nombre d'étudiants encadrés", example = "4")
	private int nombreEtudiants;

	public EnseignantDTO()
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

	public String getGrade()
	{
		return grade;
	}

	public void setGrade(String grade)
	{
		this.grade = grade;
	}

	public String getDepartement()
	{
		return departement;
	}

	public void setDepartement(String departement)
	{
		this.departement = departement;
	}

	public int getNombreEtudiants()
	{
		return nombreEtudiants;
	}

	public void setNombreEtudiants(int nombreEtudiants)
	{
		this.nombreEtudiants = nombreEtudiants;
	}

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Enseignant en EnseignantDTO
	public static EnseignantDTO fromEntity(Enseignant e)
	{
		if (e == null)
			return null;
		EnseignantDTO dto = new EnseignantDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setPrenom(e.getPrenom());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		dto.setGrade(e.getGrade());
		dto.setDepartement(e.getDepartement());
		if (e.getEtudiants() != null)
		{
			dto.setNombreEtudiants(e.getEtudiants().size());
		}
		return dto;
	}

	// Convertir une liste d'entités Enseignant en liste de EnseignantDTO
	public static List<EnseignantDTO> fromEntityList(List<Enseignant> enseignants)
	{
		List<EnseignantDTO> dtos = new ArrayList<EnseignantDTO>();
		if (enseignants == null)
			return dtos;
		for (Enseignant e : enseignants)
		{
			dtos.add(fromEntity(e));
		}
		return dtos;
	}

	// Convertir un EnseignantDTO en nouvelle entité Enseignant
	public static Enseignant toEntity(EnseignantDTO dto)
	{
		if (dto == null)
			return null;
		Enseignant e = new Enseignant();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EnseignantDTO dto, Enseignant e)
	{
		e.setNom(dto.getNom());
		e.setPrenom(dto.getPrenom());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
		e.setGrade(dto.getGrade());
		e.setDepartement(dto.getDepartement());
	}
}
