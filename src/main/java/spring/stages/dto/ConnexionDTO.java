package spring.stages.dto;

import jakarta.validation.constraints.NotBlank;

// Login et mot de passe envoyés par un client de l'API
public class ConnexionDTO
{
	@NotBlank(message = "Le login est obligatoire")
	private String username;

	@NotBlank(message = "Le mot de passe est obligatoire")
	private String password;

	public ConnexionDTO()
	{
		super();
	}

	public String getUsername()
	{
		return username;
	}

	public void setUsername(String username)
	{
		this.username = username;
	}

	public String getPassword()
	{
		return password;
	}

	public void setPassword(String password)
	{
		this.password = password;
	}
}
