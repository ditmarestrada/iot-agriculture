package com.tfm.iot.cloudapi.config;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del cliente MQTT para cloud-api.
 * Solo suscribe a EMQX — no publica nada.
 * Usa MemoryPersistence porque si pierde un mensaje,
 * EMQX lo reenvía al reconectar (QoS 1).
 */
@Configuration
public class CloudMqttConfig {

    private static final Logger log = LoggerFactory.getLogger(CloudMqttConfig.class);

    @Value("${mqtt.cloud.host}")
    private String brokerHost;

    @Value("${mqtt.cloud.port}")
    private int brokerPort;

    @Value("${mqtt.cloud.client-id}")
    private String clientId;

    @Bean
    public MqttClient mqttClient() throws MqttException {
        String brokerUrl = String.format("tcp://%s:%d", brokerHost, brokerPort);

        MqttClient client = new MqttClient(brokerUrl, clientId, new MemoryPersistence());

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(false);      // EMQX recuerda la suscripción al reconectar
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(30);

        client.connect(options);
        log.info("✅ [cloud-api] Conectado a EMQX: {}", brokerUrl);
        return client;
    }
}
