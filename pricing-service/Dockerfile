# =============================================================================
# Dockerfile - Service Tarification
# TP27 - Tests de Charge et Observabilite
# @author Zineb
# =============================================================================

# --- Phase de compilation ---
FROM maven:3.9.9-eclipse-temurin-21 AS compilation
WORKDIR /application
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# --- Phase d'execution ---
FROM eclipse-temurin:21-jre-jammy
LABEL maintainer="Zineb <zineb@example.com>"
LABEL description="Service de tarification - TP27"

# Installation curl pour healthchecks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

WORKDIR /application
COPY --from=compilation /application/target/*.jar service-tarification.jar

ENV TZ=Europe/Paris

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/application/service-tarification.jar"]