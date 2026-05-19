
# ══════════════════════════════════════════════
# Dockerfile - cloud-api
# ══════════════════════════════════════════════

# Fase 1: compilación
FROM --platform=linux/amd64 eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /app
COPY pom.xml .
RUN apt-get update && apt-get install -y maven && mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Fase 2: imagen final ligera
FROM --platform=linux/amd64 eclipse-temurin:17-jre-jammy
WORKDIR /app

COPY --from=builder /app/target/cloud-api-*.jar app.jar

ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]