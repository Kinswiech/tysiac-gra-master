# ETAP 1: budowanie aplikacji (Maven + Java 21)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
COPY models ./models
# testy uruchamiamy osobno (mvnw test), tu tylko paczka
RUN mvn -q clean package -DskipTests

# ETAP 2: uruchamianie (JRE 21 na Ubuntu - ONNX Runtime wymaga glibc, nie działa na Alpine)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY models ./models
ENV MODELS_DIR=/app/models
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
