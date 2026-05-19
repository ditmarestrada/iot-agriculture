package com.tfm.iot.sensorsimulator.simulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tfm.iot.sensorsimulator.model.SensorReading;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * Simulador de sensor agrícola.
 *
 * Publica lecturas aleatorias pero realistas cada X segundos
 * en el topic MQTT campo/sensores.
 *
 * Simula el comportamiento de un sensor LoRa real que envía
 * datos a través del gateway hacia el broker Mosquitto del edge.
 *
 * DEMO: Ocasionalmente genera valores críticos (humedad baja,
 * temperatura alta) para que el edge-processor active alertas
 * y se vea el comportamiento autónomo del sistema.
 */
@Component
public class SensorSimulator {

    private static final Logger log = LoggerFactory.getLogger(SensorSimulator.class);

    private final MqttClient mqttClient;
    private final ObjectMapper objectMapper;
    private final Random random = new Random();

    @Value("${mqtt.topic.sensores}")
    private String topic;

    @Value("${sensor.field-id}")
    private String fieldId;

    @Value("${sensor.temperature.min}")
    private double tempMin;

    @Value("${sensor.temperature.max}")
    private double tempMax;

    @Value("${sensor.humidity.min}")
    private double humidityMin;

    @Value("${sensor.humidity.max}")
    private double humidityMax;

    @Value("${sensor.ph.min}")
    private double phMin;

    @Value("${sensor.ph.max}")
    private double phMax;

    // Contador para simular condiciones críticas cada ~10 lecturas
    private int readingCount = 0;

    public SensorSimulator(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Publica una lectura cada X ms definido en application.yml.
     * Cada 10 lecturas genera valores críticos para demostrar alertas.
     */
    @Scheduled(fixedDelayString = "${sensor.interval-ms}")
    public void publishSensorReading() {
        try {
            SensorReading reading = generateReading();
            String payload = objectMapper.writeValueAsString(reading);

            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1);
            message.setRetained(false);

            mqttClient.publish(topic, message);
            log.info("📡 Publicado → {}", reading);

        } catch (MqttException e) {
            log.error("❌ Error MQTT: {}", e.getMessage());
        } catch (Exception e) {
            log.error("❌ Error generando lectura: {}", e.getMessage());
        }
    }

    /**
     * Genera lectura con valores realistas.
     * Cada 10 lecturas simula condición crítica para la demo.
     */
    private SensorReading generateReading() {
        readingCount++;
        double temperature;
        double humidity;

        if (readingCount % 10 == 0) {
            // Condición crítica para activar alertas en el edge-processor
            temperature = 34.0 + random.nextDouble() * 4;
            humidity    = 20.0 + random.nextDouble() * 15;
            log.warn("⚠️  Generando condición crítica (lectura #{})", readingCount);
        } else {
            temperature = tempMin + random.nextDouble() * (tempMax - tempMin);
            humidity    = humidityMin + random.nextDouble() * (humidityMax - humidityMin);
        }

        double ph = phMin + random.nextDouble() * (phMax - phMin);

        // Redondear a 2 decimales
        temperature = Math.round(temperature * 100.0) / 100.0;
        humidity    = Math.round(humidity * 100.0) / 100.0;
        ph          = Math.round(ph * 100.0) / 100.0;

        return new SensorReading(fieldId, "sensor-001", temperature, humidity, ph);
    }
}