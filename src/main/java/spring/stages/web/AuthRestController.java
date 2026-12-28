package spring.stages.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import spring.stages.dto.ApiErreurDTO;
import spring.stages.dto.ConnexionDTO;
import spring.stages.dto.JetonDTO;
import spring.stages.model.Personne;
import spring.stages.security.JwtUtil;
import spring.stages.service.IPersonneService;

// Connexion des clients de l'API (CSR JavaScript, Angular, Flutter...) : renvoie un jeton JWT
@Tag(name = "Authentification", description = "Obtenir le jeton JWT à envoyer avec chaque appel de l'API")
@RestController
@RequestMapping(value = "/api/auth")
public class AuthRestController
{
	@Autowired // vérifie le login et le mot de passe dans la table personne
	private AuthenticationManager authenticationManager;

	@Autowired // injection du service personne
	private IPersonneService personneService;

	@Autowired // création du jeton
	private JwtUtil jwtUtil;

	@Operation(summary = "Se connecter", description = "Vérifie le login et le mot de passe et retourne un jeton JWT valable 2 heures.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Connexion réussie"),
			@ApiResponse(responseCode = "400", description = "Login ou mot de passe non saisi"),
			@ApiResponse(responseCode = "401", description = "Login ou mot de passe incorrect")
	})
	@SecurityRequirements // seul endpoint accessible sans jeton
	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public ResponseEntity<?> connecter(@Valid @RequestBody ConnexionDTO dto)
	{
		try
		{
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
		}
		catch (AuthenticationException e)
		{
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(new ApiErreurDTO("Login ou mot de passe incorrect", 401));
		}
		Personne p = personneService.getPersonne(dto.getUsername());
		return ResponseEntity.ok(new JetonDTO(jwtUtil.genererJeton(p), p));
	}
}
