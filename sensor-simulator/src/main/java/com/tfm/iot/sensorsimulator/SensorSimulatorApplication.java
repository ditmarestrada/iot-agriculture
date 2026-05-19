package com.tfm.iot.sensorsimulator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Sensor Simulator - Aplicación principal
 *
 * NOTA ARQUITECTÓNICA: Este microservicio SOLO existe en la demo académica.
 * En producción real este rol lo cumple el gateway LoRa físico,
 * que recibe datos de los sensores por radio y los publica en el
 * broker MQTT del nodo edge.
 */
@SpringBootApplication
@EnableScheduling
public class SensorSimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SensorSimulatorApplication.class, args);
    }

}
