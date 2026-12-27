package spring.stages;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Sécurité "Stateful" avec des utilisateurs en base de données (atelier 06, partie 01).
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
