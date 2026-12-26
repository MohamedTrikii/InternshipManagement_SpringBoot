package spring.stages.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiErreurDTO
{
	private String message;
	private int statut;
	private Map<String, String> erreurs = new LinkedHashMap<String, String>();

	public ApiErreurDTO()
	{
		super();
	}

	public ApiErreurDTO(String message, int statut)
	{
		this.message = message;
		this.statut = statut;
	}

	public ApiErreurDTO(String message, int statut, Map<String, String> erreurs)
	{
		this.message = message;
		this.statut = statut;
		if (erreurs != null)
			this.erreurs = erreurs;
	}

	public String getMessage()
	{
		return message;
	}

	public void setMessage(String message)
	{
		this.message = message;
	}

	public int getStatut()
	{
		return statut;
	}

	public void setStatut(int statut)
	{
		this.statut = statut;
	}

	public Map<String, String> getErreurs()
	{
		return erreurs;
	}

	public void setErreurs(Map<String, String> erreurs)
	{
		this.erreurs = erreurs;
	}
}
