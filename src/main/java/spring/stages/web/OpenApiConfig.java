package spring.stages.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

// Configuration Swagger / OpenAPI pour documenter l'API REST de gestion des stages
@Configuration
public class OpenApiConfig
{
	@Bean
	public OpenAPI gestionStagesOpenAPI()
	{
		return new OpenAPI()
				.info(new Info()
						.title("API Gestion des Stages")
						.version("1.0")
						.description("Documentation OpenAPI des endpoints REST (administration, espace enseignant et espace étudiant)."));
	}
}
