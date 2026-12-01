package spring.stages;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionStagesApplication
{
	public static void main(String[] args)
	{
		// démarrer Spring Boot (lecture de application.properties et mécanisme ORM)
		SpringApplication.run(GestionStagesApplication.class, args);
	}
}
