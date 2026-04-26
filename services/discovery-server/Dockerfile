FROM eclipse-temurin:21-jre
LABEL authors="filip"
WORKDIR /app
COPY services/discovery-server/target/*.jar app.jar
ENTRYPOINT ["java", "-Xmx200m", "-jar", "app.jar"]
