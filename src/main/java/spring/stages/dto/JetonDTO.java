package spring.stages.dto;

import spring.stages.model.Personne;

// Réponse à une connexion réussie : le jeton JWT et l'utilisateur connecté
public class JetonDTO
{
	private String token;
	private Long id;
	private String role;
	private String nom;

	public JetonDTO()
	{
		super();
	}

	public JetonDTO(String token, Personne p)
	{
		this.token = token;
		this.id = p.getId();
		this.role = p.getRole();
		this.nom = p.getRole().equals("ADMIN") ? "Administrateur" : p.getPrenom() + " " + p.getNom();
	}

	public String getToken()
	{
		return token;
	}

	public void setToken(String token)
	{
		this.token = token;
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getRole()
	{
		return role;
	}

	public void setRole(String role)
	{
		this.role = role;
	}

	public String getNom()
	{
		return nom;
	}

	public void setNom(String nom)
	{
		this.nom = nom;
	}
}
