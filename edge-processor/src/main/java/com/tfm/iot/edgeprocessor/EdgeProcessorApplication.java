package com.tfm.iot.edgeprocessor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Edge Processor - Aplicación principal
 *
 * Componente central del nodo edge agrícola.
 * Opera de forma completamente autónoma sin necesidad
 * de conectividad con la nube (offline-first).
 */
@SpringBootApplication
@EnableScheduling
public class EdgeProcessorApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdgeProcessorApplication.class, args);
    }

}
