package com.tfm.iot.edgeprocessor.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tfm.iot.edgeprocessor.model.SensorReading;
import com.tfm.iot.edgeprocessor.repository.SensorReadingRepository;
import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Map;

/**
 * Procesador edge principal.
 *
 * Se suscribe al topic MQTT de sensores y por cada mensaje:
 * 1. Deserializa la lectura JSON
 * 2. Evalúa umbrales → decide si activar actuadores
 * 3. Persiste la lectura en H2 local (pendingSync = true)
 *
 * Opera completamente autónomo sin necesidad de internet.
 * La sincronización con cloud la gestiona CloudSyncService.
 */
@Component
public class EdgeProcessor implements MqttCallback {

    private static final Logger log = LoggerFactory.getLogger(EdgeProcessor.class);

    private final MqttClient mqttClient;
    private final SensorReadingRepository repository;
    private final ObjectMapper objectMapper;

    @Value("${mqtt.edge.topic.subscribe}")
    private String topicSubscribe;

    @Value("${mqtt.edge.topic.actuator}")
    private String topicActuator;
    
    @Value("${edge.thresholds.humidity-min}")
    private double humidityMin;
    
    @Value("${edge.thresholds.temperature-max}")
    private double temperatureMax;

    public EdgeProcessor(MqttClient mqttClient, SensorReadingRepository repository) {
        this.mqttClient = mqttClient;
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Al arrancar el microservicio se suscribe al topic MQTT.
     * Esto ocurre aunque no haya conexión con la nube.
     */
    @PostConstruct
    public void subscribe() throws MqttException {
        mqttClient.setCallback(this);
        mqttClient.subscribe(topicSubscribe, 1);
        log.info("✅ Edge processor suscrito a: {}", topicSubscribe);
        log.info("⚡ Modo offline-first activo - operando autónomamente");
    }

    /**
     * Recibe cada mensaje MQTT del sensor.
     * Este método se ejecuta sin importar si hay internet o no.
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) {
        try {
            String payload = new String(message.getPayload());
            log.debug("📨 Mensaje recibido en {}: {}", topic, payload);

            // Deserializar el JSON del sensor
            Map<String, Object> raw = objectMapper.readValue(payload, Map.class);

            String fieldId     = (String) raw.get("fieldId");
            String sensorId    = (String) raw.get("sensorId");
            double temperature = ((Number) raw.get("temperature")).doubleValue();
            double humidity    = ((Number) raw.get("humidity")).doubleValue();
            double ph          = ((Number) raw.get("ph")).doubleValue();

            // Evaluar umbrales y determinar estado
            String status = evaluateThresholds(temperature, humidity, fieldId);

            // Persistir en H2 local (offline-first)
            SensorReading reading = new SensorReading(
                    fieldId, sensorId, temperature, humidity, ph, status
            );
            repository.save(reading);
            log.info("💾 Persistido localmente → {}", reading);

        } catch (Exception e) {
            log.error("❌ Error procesando mensaje MQTT: {}", e.getMessage());
        }
    }

    /**
     * Evalúa los umbrales y activa actuadores si es necesario.
     * Todo esto ocurre localmente, sin necesidad de internet.
     */
    private String evaluateThresholds(double temperature, double humidity, String fieldId) {
        String status = "NORMAL";

        if (humidity < humidityMin) {
            status = "ALERT_HUMIDITY";
            activateIrrigation(fieldId, humidity);
        }

        if (temperature > temperatureMax) {
            status = "ALERT_TEMPERATURE";
            log.warn("🌡️  ALERTA CALOR en {}: {}°C (máx: {}°C)",
                    fieldId, temperature, temperatureMax);
        }

        return status;
    }

    /**
     * Simula la activación del actuador de riego.
     * En producción real publicaría un mensaje MQTT al actuador LoRa.
     */
    private void activateIrrigation(String fieldId, double humidity) {
        try {
            String command = String.format(
                    "{\"fieldId\":\"%s\",\"action\":\"ACTIVATE_IRRIGATION\",\"reason\":\"humidity=%.1f%%\"}",
                    fieldId, humidity
            );
            MqttMessage actuatorMsg = new MqttMessage(command.getBytes());
            actuatorMsg.setQos(1);
            mqttClient.publish(topicActuator, actuatorMsg);
            log.warn("💧 RIEGO ACTIVADO en {} | Humedad: {}% (mín: {}%)",
                    fieldId, humidity, humidityMin);
        } catch (MqttException e) {
            log.error("❌ Error activando riego: {}", e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("⚠️  Conexión con broker MQTT perdida: {}", cause.getMessage());
        log.info("🔄 Intentando reconexión automática...");
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        log.debug("✅ Mensaje entregado al actuador");
    }
}