FROM maven:3.9-eclipse-temurin-21 AS build
LABEL authors="filip"
WORKDIR /app
COPY pom.xml .
COPY services/catalog-service/pom.xml services/catalog-service/pom.xml
COPY services/catalog-service/src services/catalog-service/src
RUN mvn clean package -DskipTests -pl services/catalog-service -am

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/services/catalog-service/target/*.jar app.jar
ENTRYPOINT ["java", "-Xmx200m", "-jar", "app.jar"]