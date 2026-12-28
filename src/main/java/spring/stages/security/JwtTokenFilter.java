package spring.stages.security;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Lit le jeton JWT de l'en-tête "Authorization: Bearer ..." à chaque appel de l'API.
// Pas de @Component : le filtre est ajouté dans SecurityConfig, pour les URLs /api/** seulement.
public class JwtTokenFilter extends OncePerRequestFilter
{
	private JwtUtil jwtUtil;

	public JwtTokenFilter(JwtUtil jwtUtil)
	{
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException
	{
		String entete = request.getHeader("Authorization");
		if (entete != null && entete.startsWith("Bearer "))
		{
			try
			{
				SecurityContextHolder.getContext().setAuthentication(jwtUtil.getAuthentication(entete.substring(7)));
			}
			catch (JwtException | IllegalArgumentException e)
			{
				// jeton invalide ou expiré : l'utilisateur n'est pas authentifié (réponse 401)
				SecurityContextHolder.clearContext();
			}
		}
		chain.doFilter(request, response);
	}
}
