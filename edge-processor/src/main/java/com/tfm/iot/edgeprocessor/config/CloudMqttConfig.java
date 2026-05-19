package com.tfm.iot.edgeprocessor.config;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MqttDefaultFilePersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del broker MQTT cloud (EMQX).
 *
 * Este cliente SOLO publica — envía lecturas acumuladas en H2
 * hacia EMQX cuando hay conectividad de red.
 *
 * Diferencias clave respecto a EdgeMqttConfig:
 * - FilePersistence: guarda en disco los mensajes pendientes de PUBACK
 * - connectionTimeout corto: falla rápido si no hay red (modo offline)
 * - Arranca sin explotar si EMQX no está disponible al inicio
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

    @Bean("mqttCloudClient")
    public MqttClient mqttCloudClient() throws MqttException {
        String brokerUrl = String.format("tcp://%s:%d", brokerHost, brokerPort);

        // FilePersistence: si el proceso muere con mensajes pendientes de PUBACK,
        // los recupera al reiniciar. Crítico para QoS 1 con garantía real.
        MqttClient client = new MqttClient(
                brokerUrl,
                clientId,
                new MqttDefaultFilePersistence("./mqtt-cloud-persistence")
        );

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(false);
        options.setAutomaticReconnect(true); // reintenta la conexión TCP en background
        options.setConnectionTimeout(5);     // falla rápido → CloudSyncService detecta offline
        options.setKeepAliveInterval(30);

        try {
            client.connect(options);
            log.info("✅ [Cloud] Conectado a EMQX: {}", brokerUrl);
        } catch (MqttException e) {
            // Modo offline al arrancar — normal en demo con red desconectada
            // automaticReconnect intentará reconectar en background
            log.warn("📵 [Cloud] EMQX no disponible al arrancar — modo offline activo");
        }

        return client;
    }
}