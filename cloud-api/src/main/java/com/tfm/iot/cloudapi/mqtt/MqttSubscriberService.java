package com.tfm.iot.cloudapi.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tfm.iot.cloudapi.service.SensorReadingService;
import jakarta.annotation.PostConstruct;
import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Suscriptor MQTT — infraestructura pura.
 * Responsabilidad única: recibir mensajes de EMQX y delegar
 * en SensorReadingService. No conoce JPA ni lógica de negocio.
 */
@Service
public class MqttSubscriberService {

    private static final Logger log = LoggerFactory.getLogger(MqttSubscriberService.class);

    private final MqttClient mqttClient;
    private final SensorReadingService sensorReadingService;
    private final ObjectMapper objectMapper;

    @Value("${mqtt.cloud.topic.subscribe}")  // cloud/lecturas/#
    private String topic;

    public MqttSubscriberService(
            MqttClient mqttClient,
            SensorReadingService sensorReadingService,
            ObjectMapper objectMapper
    ) {
        this.mqttClient = mqttClient;
        this.sensorReadingService = sensorReadingService;
        this.objectMapper = objectMapper;
    }

    /**
     * Se suscribe al topic tras arrancar Spring.
     * El # al final captura cualquier fieldId:
     * cloud/lecturas/finca-norte, cloud/lecturas/finca-sur, etc.
     */
    @PostConstruct
    public void subscribe() throws MqttException {
        mqttClient.subscribe(topic, 1, (t, message) -> {
            try {
                log.info("📨 Mensaje recibido en topic: {}", t);

                Map<String, Object> payload = objectMapper.readValue(
                        message.getPayload(), Map.class
                );

                sensorReadingService.save(payload);

            } catch (Exception e) {
                log.error("❌ Error procesando mensaje MQTT: {}", e.getMessage());
            }
        });

        log.info("✅ Suscrito a EMQX en topic: {}", topic);
    }
}