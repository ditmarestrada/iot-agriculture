package com.tfm.iot.cloudapi.service;

import com.tfm.iot.cloudapi.model.SensorReading;
import com.tfm.iot.cloudapi.repository.SensorReadingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Servicio de lecturas de sensores.
 * Gestiona la lógica de negocio entre el controller y el repository.
 */
@Service
public class SensorReadingService {

    private static final Logger log = LoggerFactory.getLogger(SensorReadingService.class);

    private final SensorReadingRepository repository;

    public SensorReadingService(SensorReadingRepository repository) {
        this.repository = repository;
    }

    /**
     * Recibe y persiste una lectura sincronizada desde el edge.
     * El timestamp viene del edge para conservar la fecha real de la lectura.
     */
    public SensorReading save(Map<String, Object> payload) {
        String messageId = (String) payload.get("messageId");

        // Deduplicación — ignora si ya procesamos este mensaje
        if (messageId != null && repository.existsByMessageId(messageId)) {
            log.warn("⚠️ Mensaje duplicado ignorado: {}", messageId);
            return null;
        }
        
        String fieldId     = (String) payload.get("fieldId");
        String sensorId    = (String) payload.get("sensorId");
        double temperature = ((Number) payload.get("temperature")).doubleValue();
        double humidity    = ((Number) payload.get("humidity")).doubleValue();
        double ph          = ((Number) payload.get("ph")).doubleValue();
        String status      = (String) payload.get("status");
        String tsRaw       = (String) payload.get("timestamp");
        LocalDateTime timestamp = LocalDateTime.parse(tsRaw);

        SensorReading reading = new SensorReading(
                messageId, fieldId, sensorId, temperature, humidity, ph, status, timestamp
        );

        repository.save(reading);
        log.info("☁️  Recibido desde edge → {}", reading);
        return reading;
    }

    /**
     * Devuelve todas las lecturas ordenadas por fecha descendente.
     * El dashboard las consume cada 3 segundos.
     */
    public List<SensorReading> findAll() {
        return repository.findAllByOrderByTimestampDesc();
    }

    /**
     * Devuelve las últimas 10 lecturas de una finca concreta.
     */
    public List<SensorReading> findByFieldId(String fieldId) {
        return repository.findTop10ByFieldIdOrderByTimestampDesc(fieldId);
    }

    /**
     * Devuelve solo las lecturas con alertas.
     */
    public List<SensorReading> findAlerts() {
        return repository.findByStatusOrderByTimestampDesc("ALERT_HUMIDITY");
    }
}