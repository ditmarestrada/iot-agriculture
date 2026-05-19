package com.tfm.iot.cloudapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Cloud API - Aplicación principal
 *
 * Recibe datos sincronizados desde el nodo edge,
 * los almacena y los expone via REST y dashboard web.
 */
@SpringBootApplication
public class CloudApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudApiApplication.class, args);
    }

}
