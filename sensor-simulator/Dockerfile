# ══════════════════════════════════════════════
# Dockerfile - sensor-simulator
# Optimizado para Mac M1 (ARM64) y AMD64
# ══════════════════════════════════════════════

# Fase 1: compilación
FROM --platform=linux/amd64 eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /app

# Copia primero el pom.xml para aprovechar caché de Docker
# Si el pom.xml no cambia, Maven no re-descarga dependencias
COPY pom.xml .
RUN apt-get update && apt-get install -y maven && mvn dependency:go-offline

# Copia el código fuente y compila
COPY src ./src
RUN mvn clean package -DskipTests

# ──────────────────────────────────────────────
# Fase 2: imagen final ligera (sin JDK, solo JRE)
FROM --platform=linux/amd64 eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copia solo el JAR compilado
COPY --from=builder /app/target/sensor-simulator-*.jar app.jar

# Variables de entorno por defecto (sobreescritas en docker-compose)
ENV MQTT_BROKER_HOST=mqtt-broker
ENV MQTT_BROKER_PORT=1883
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]