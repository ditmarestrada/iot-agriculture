package com.tfm.iot.cloudapi.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entidad JPA para persistir lecturas recibidas desde el edge.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)          // ← garantía a nivel de BD, no solo código
    private String messageId;       // ← nuevo, UUID que viene del edge

    private String fieldId;
    private String sensorId;
    private double temperature;
    private double humidity;
    private double ph;
    private String status;
    private LocalDateTime timestamp;

    public SensorReading(String messageId, String fieldId, String sensorId,
                         double temperature, double humidity,
                         double ph, String status, LocalDateTime timestamp) {
        this.messageId   = messageId;   // ← nuevo
        this.fieldId     = fieldId;
        this.sensorId    = sensorId;
        this.temperature = temperature;
        this.humidity    = humidity;
        this.ph          = ph;
        this.status      = status;
        this.timestamp   = timestamp;
    }
}

