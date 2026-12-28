package spring.stages.security;

import java.security.Key;
import java.util.Date;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import spring.stages.model.Personne;

// Création et lecture des jetons JWT (atelier 06, partie 02 "Stateless")
@Component
public class JwtUtil
{
	// clé générée au démarrage, comme dans l'atelier : après un redémarrage, il faut se reconnecter
	private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	private static final long VALIDITE = 2 * 3600000; // 2 heures

	// générer le jeton d'une personne authentifiée
	public String genererJeton(Personne p)
	{
		return Jwts.builder()
				.setSubject(p.getUsername())
				.claim("id", p.getId())
				.claim("role", p.getRole())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + VALIDITE))
				.signWith(SECRET_KEY)
				.compact();
	}

	// lire le jeton : une exception est levée s'il est modifié ou expiré
	public UsernamePasswordAuthenticationToken getAuthentication(String jeton)
	{
		Claims claims = Jwts.parserBuilder()
				.setSigningKey(SECRET_KEY)
				.build()
				.parseClaimsJws(jeton)
				.getBody();
		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
				claims.getSubject(), null,
				List.of(new SimpleGrantedAuthority("ROLE_" + claims.get("role", String.class))));
		// l'id de la personne sert à vérifier qu'elle n'accède qu'à ses propres données
		auth.setDetails(claims.get("id", Long.class));
		return auth;
	}
}
