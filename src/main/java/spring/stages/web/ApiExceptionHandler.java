package spring.stages.web;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.service.WorkflowException;

@RestControllerAdvice
public class ApiExceptionHandler
{
	// le format JSON est réservé à l'API : pour les pages SSR, l'exception est relancée
	// et Spring Boot affiche la page error.html
	private boolean estAppelApi(HttpServletRequest request)
	{
		return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErreurDTO> gestionValidation(MethodArgumentNotValidException exception)
	{
		Map<String, String> erreurs = new LinkedHashMap<String, String>();
		for (FieldError erreur : exception.getBindingResult().getFieldErrors())
			erreurs.put(erreur.getField(), erreur.getDefaultMessage());
		ApiErreurDTO reponse = new ApiErreurDTO("Données invalides", 400, erreurs);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErreurDTO> gestionJsonInvalide(HttpMessageNotReadableException exception)
	{
		ApiErreurDTO reponse = new ApiErreurDTO("Données invalides", 400);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErreurDTO> gestionParametreInvalide(MethodArgumentTypeMismatchException exception, HttpServletRequest request) throws MethodArgumentTypeMismatchException
	{
		if (!estAppelApi(request))
			throw exception;
		ApiErreurDTO reponse = new ApiErreurDTO("Paramètre invalide : " + exception.getName(), 400);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiErreurDTO> gestionMethodeNonAutorisee(HttpRequestMethodNotSupportedException exception, HttpServletRequest request) throws HttpRequestMethodNotSupportedException
	{
		if (!estAppelApi(request))
			throw exception;
		ApiErreurDTO reponse = new ApiErreurDTO("Méthode non autorisée", 405);
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(reponse);
	}

	// rôle insuffisant (@Secured) ou données d'un autre utilisateur
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiErreurDTO> gestionAccesRefuse(AccessDeniedException exception, HttpServletRequest request) throws AccessDeniedException
	{
		if (!estAppelApi(request))
			throw exception;
		ApiErreurDTO reponse = new ApiErreurDTO("Accès refusé", 403);
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(reponse);
	}

	// action refusée par le workflow du stage
	@ExceptionHandler(WorkflowException.class)
	public ResponseEntity<ApiErreurDTO> gestionWorkflow(WorkflowException exception, HttpServletRequest request)
	{
		if (!estAppelApi(request))
			throw exception;
		ApiErreurDTO reponse = new ApiErreurDTO(exception.getMessage(), 409);
		return ResponseEntity.status(HttpStatus.CONFLICT).body(reponse);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiErreurDTO> gestionRessourceIntrouvable(NoResourceFoundException exception, HttpServletRequest request) throws NoResourceFoundException
	{
		if (!estAppelApi(request))
			throw exception;
		ApiErreurDTO reponse = new ApiErreurDTO("Ressource introuvable", 404);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(reponse);
	}

	// Paramètre hors limites (page négative, taille nulle, ...)
	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ApiErreurDTO> gestionParametreHorsLimites(HandlerMethodValidationException exception)
	{
		ApiErreurDTO reponse = new ApiErreurDTO("Paramètre invalide", 400);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
	}
}
