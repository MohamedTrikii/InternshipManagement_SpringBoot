package spring.stages;

import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;

import spring.stages.dto.ApiErreurDTO;
import spring.stages.security.JwtTokenFilter;
import spring.stages.security.JwtUtil;

// Deux approches, avec les mêmes utilisateurs en base de données (atelier 06) :
//   - pages SSR : "Stateful", l'utilisateur est conservé dans la session (partie 01) ;
//   - API REST  : "Stateless", chaque appel envoie un jeton JWT (partie 02).
// Les rôles autorisés sont indiqués dans les contrôleurs avec l'annotation @Secured.
@SuppressWarnings({ "deprecation", "removal" }) // écriture de l'atelier, dépréciée dans Spring Security 6
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(securedEnabled = true) // pour activer l'annotation @Secured
public class SecurityConfig
{
	// mots de passe non chiffrés, comme dans l'atelier
	@Bean
	public PasswordEncoder passwordEncoder()
	{
		return NoOpPasswordEncoder.getInstance();
	}

	// définir les utilisateurs et leurs rôles à partir de la base de données
	@Autowired // pour l'injection de dépendances
	public void globalConfig(AuthenticationManagerBuilder auth, DataSource dataSource) throws Exception
	{
		auth.jdbcAuthentication()
			.dataSource(dataSource)
			.usersByUsernameQuery("select username as principal, password as credentials, actived"
					+ " from personne where username = ?")
			.authoritiesByUsernameQuery("select username as principal, role"
					+ " from personne where username = ?")
			.rolePrefix("ROLE_");
	}

	// utilisé par AuthRestController pour vérifier le login et le mot de passe
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception
	{
		return configuration.getAuthenticationManager();
	}

	// API REST : pas de session, un jeton JWT à chaque appel
	@Bean
	@Order(1) // examinée avant la configuration des pages SSR
	public SecurityFilterChain apiFilterChain(HttpSecurity http, JwtUtil jwtUtil, ObjectMapper mapper) throws Exception
	{
		http
			.securityMatcher("/api/**")
			.cors().and() // autoriser le serveur CSR (voir corsConfigurationSource)
			.csrf().disable()
			.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
			.authorizeRequests()
				.requestMatchers("/api/auth/login").permitAll()
				.anyRequest().authenticated()
				.and()
			// sans jeton valide : réponse JSON 401, et non une redirection vers /login
			.exceptionHandling().authenticationEntryPoint((request, response, e) -> {
				response.setStatus(401);
				response.setContentType("application/json;charset=UTF-8");
				mapper.writeValue(response.getOutputStream(), new ApiErreurDTO("Authentification requise", 401));
			}).and()
			.addFilterBefore(new JwtTokenFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	// CORS : le client CSR est sur un autre serveur (autre port), donc le navigateur
	// n'accepte ses appels à l'API que si son adresse est autorisée ici (application.properties)
	@Bean
	public CorsConfigurationSource corsConfigurationSource(@Value("${cors.origines}") List<String> origines)
	{
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(origines);
		cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
		cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", cors);
		return source;
	}

	// pages SSR : session et formulaire de connexion
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
	{
		http
			.csrf().disable() // désactiver la protection contre CSRF
			.authorizeRequests()
				.requestMatchers("/css/**").permitAll() // la page d'authentification a besoin des styles
				.requestMatchers("/login", "/inscription").permitAll() // connexion et inscription d'un nouvel étudiant
				.anyRequest()
					.authenticated() // il faut s'authentifier pour accéder à toutes les autres URLs
					.and()
			.formLogin()
				.loginPage("/login") // page d'authentification (template)
				.permitAll()
				.defaultSuccessUrl("/accueil", true) // page d'accueil
				.and()
			.logout()
				.invalidateHttpSession(true)
				.logoutUrl("/logout")
				.permitAll();
		return http.build();
	}
}
