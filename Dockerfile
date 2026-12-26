FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/gestion-stages-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Africa/Tunis", "-jar", "app.jar"]
