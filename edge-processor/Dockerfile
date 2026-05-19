# ══════════════════════════════════════════════
# Dockerfile - edge-processor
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

# Directorio para la BD H2 persistente
VOLUME /data

COPY --from=builder /app/target/edge-processor-*.jar app.jar

ENV MQTT_BROKER_HOST=mqtt-broker
ENV MQTT_BROKER_PORT=1883
ENV CLOUD_API_URL=http://cloud-api:8080
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]