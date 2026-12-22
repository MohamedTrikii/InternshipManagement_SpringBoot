package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.Etudiant;

// DTO représentant un étudiant pour l'API REST (sans exposer les entités JPA)
@Schema(description = "Représentation d'un étudiant")
public class EtudiantDTO
{
	@Schema(description = "Identifiant unique de l'étudiant", example = "1")
	private Long id;

	@Schema(description = "Nom de famille", example = "Ben Ali")
	@NotNull(message = "Le nom est obligatoire")
	@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
	private String nom;

	@Schema(description = "Prénom", example = "Youssef")
	@NotNull(message = "Le prénom est obligatoire")
	@Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
	private String prenom;

	@Schema(description = "Adresse email", example = "youssef.benali@etu.univ.tn")
	@Email(message = "L'adresse email est invalide")
	@Size(max = 50, message = "L'email ne doit pas dépasser 50 caractères")
	private String email;

	@Schema(description = "Numéro de téléphone", example = "22123456")
	@Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
	private String telephone;

	@Schema(description = "Numéro de matricule étudiant", example = "ETU202601")
	@NotNull(message = "Le matricule est obligatoire")
	@Size(min = 3, max = 20, message = "Le matricule doit contenir entre 3 et 20 caractères")
	private String matricule;

	@Schema(description = "Niveau d'études", example = "3ème année Génie Logiciel")
	@Size(max = 50, message = "Le niveau ne doit pas dépasser 50 caractères")
	private String niveau;

	// identifiant et nom de l'encadrant (coupe la boucle bidirectionnelle)
	@Schema(description = "Identifiant de l'enseignant encadrant", example = "2")
	private Long encadrantId;

	@Schema(description = "Nom complet de l'enseignant encadrant", example = "Sami Trabelsi")
	private String encadrantNom;

	// identifiant du stage associé (coupe la boucle bidirectionnelle)
	@Schema(description = "Identifiant du stage associé", example = "10")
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

	// ===== Conversions entité <-> DTO (mapping manuel, CONVENTIONS §8) =====

	// Convertir une entité Etudiant en EtudiantDTO
	public static EtudiantDTO fromEntity(Etudiant e)
	{
		if (e == null)
			return null;
		EtudiantDTO dto = new EtudiantDTO();
		dto.setId(e.getId());
		dto.setNom(e.getNom());
		dto.setPrenom(e.getPrenom());
		dto.setEmail(e.getEmail());
		dto.setTelephone(e.getTelephone());
		dto.setMatricule(e.getMatricule());
		dto.setNiveau(e.getNiveau());
		if (e.getEncadrant() != null)
		{
			dto.setEncadrantId(e.getEncadrant().getId());
			dto.setEncadrantNom(e.getEncadrant().getPrenom() + " " + e.getEncadrant().getNom());
		}
		if (e.getStage() != null)
		{
			dto.setStageId(e.getStage().getId());
		}
		return dto;
	}

	// Convertir une liste d'entités Etudiant en liste de EtudiantDTO
	public static List<EtudiantDTO> fromEntityList(List<Etudiant> etudiants)
	{
		List<EtudiantDTO> dtos = new ArrayList<EtudiantDTO>();
		if (etudiants == null)
			return dtos;
		for (Etudiant e : etudiants)
		{
			dtos.add(fromEntity(e));
		}
		return dtos;
	}

	// Convertir un EtudiantDTO en nouvelle entité Etudiant
	public static Etudiant toEntity(EtudiantDTO dto)
	{
		if (dto == null)
			return null;
		Etudiant e = new Etudiant();
		copierChamps(dto, e);
		return e;
	}

	// Copier les champs modifiables du DTO vers une entité existante
	public static void copierChamps(EtudiantDTO dto, Etudiant e)
	{
		e.setNom(dto.getNom());
		e.setPrenom(dto.getPrenom());
		e.setEmail(dto.getEmail());
		e.setTelephone(dto.getTelephone());
		e.setMatricule(dto.getMatricule());
		e.setNiveau(dto.getNiveau());
	}
}
