package com.tfm.iot.edgeprocessor.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entidad JPA para persistir lecturas de sensores en H2 local.
 * Cada lectura se almacena localmente en el edge,
 * independientemente de si hay conexión con la nube o no.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fieldId;
    private String sensorId;
    private double temperature;
    private double humidity;
    private double ph;
    private String status;
    private LocalDateTime timestamp;

    // true  = pendiente de sincronizar con cloud
    // false = ya sincronizado
    private boolean pendingSync = true;

    public SensorReading(String fieldId, String sensorId,
                         double temperature, double humidity,
                         double ph, String status) {
        this.fieldId     = fieldId;
        this.sensorId    = sensorId;
        this.temperature = temperature;
        this.humidity    = humidity;
        this.ph          = ph;
        this.status      = status;
        this.timestamp   = LocalDateTime.now();
        this.pendingSync = true;
    }
}
