package com.tfm.iot.sensorsimulator.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Modelo de datos del sensor.
 * Solo se usa para serializar a JSON y publicar en MQTT.
 * No se persiste en ninguna base de datos.
 */
@Data
public class SensorReading {

    private String fieldId;
    private String sensorId;
    private double temperature;
    private double humidity;
    private double ph;
    private String status;
    private LocalDateTime timestamp;

    public SensorReading(String fieldId, String sensorId,
                         double temperature, double humidity, double ph) {
        this.fieldId     = fieldId;
        this.sensorId    = sensorId;
        this.temperature = temperature;
        this.humidity    = humidity;
        this.ph          = ph;
        this.timestamp   = LocalDateTime.now();
        this.status      = "NORMAL";
    }
}