package com.tfm.iot.edgeprocessor.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del broker MQTT local (Mosquitto - edge).
 *
 * Este cliente SOLO suscribe — recibe datos del sensor-simulator
 * a través del broker Mosquitto del nodo edge.
 *
 * Usa MemoryPersistence porque si pierde un mensaje en tránsito,
 * no importa: el dato ya está guardado en H2 por el handler.
 */
@Configuration
public class EdgeMqttConfig {

    private static final Logger log = LoggerFactory.getLogger(EdgeMqttConfig.class);

    @Value("${mqtt.edge.host}")
    private String brokerHost;

    @Value("${mqtt.edge.port}")
    private int brokerPort;

    @Value("${mqtt.edge.client-id}")
    private String clientId;

    @Bean
    public MqttClient mqttClient() throws MqttException {
        String brokerUrl = String.format("tcp://%s:%d", brokerHost, brokerPort);
        log.info("Conectando al broker MQTT: {}", brokerUrl);

        MqttClient client = new MqttClient(
                brokerUrl,
                clientId,
                new MemoryPersistence()
        );

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(false); //false el broker recuerda las suscripciones del edge-processor aunque se desconecte y reconecte
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(60);
        options.setAutomaticReconnect(true);

        client.connect(options);
        log.info("✅ [Edge] Conectado al broker MQTT Mosquitto correctamente");

        return client;
    }
}