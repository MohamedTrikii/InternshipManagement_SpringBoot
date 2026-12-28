package spring.stages.web;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

// utilisateur connecté à l'API, tel que JwtTokenFilter le crée à partir du jeton
class UtilisateurTest
{
	static UsernamePasswordAuthenticationToken utilisateur(String role, Long id)
	{
		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
				"test", null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
		auth.setDetails(id);
		return auth;
	}
}
