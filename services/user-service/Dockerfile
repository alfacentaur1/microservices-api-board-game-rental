FROM maven:3.9-eclipse-temurin-21 AS build
LABEL authors="filip"
WORKDIR /app
COPY pom.xml .
COPY services/user-service/pom.xml services/user-service/pom.xml
COPY services/user-service/src services/user-service/src
RUN mvn clean package -DskipTests -pl services/user-service -am

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/services/user-service/target/*.jar app.jar
ENTRYPOINT ["java", "-Xmx200m", "-jar", "app.jar"]