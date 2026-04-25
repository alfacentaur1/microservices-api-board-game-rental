FROM maven:3.9-eclipse-temurin-21 AS build
LABEL authors="filip"
WORKDIR /app
COPY pom.xml .
COPY services/loan-service/pom.xml services/loan-service/pom.xml
COPY services/loan-service/src services/loan-service/src
RUN mvn clean package -DskipTests -pl services/loan-service -am

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/services/loan-service/target/*.jar app.jar
ENTRYPOINT ["java", "-Xmx200m", "-jar", "app.jar"]