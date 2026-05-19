package com.tfm.iot.edgeprocessor.sync;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tfm.iot.edgeprocessor.model.SensorReading;
import com.tfm.iot.edgeprocessor.repository.SensorReadingRepository;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de sincronización Edge → Cloud.
 *
 * Cada X segundos intenta enviar las lecturas pendientes a la cloud-api.
 * Si no hay conexión (modo offline) simplemente lo reintenta en el
 * siguiente ciclo sin perder ningún dato.
 *
 * Este es el componente que demuestra el comportamiento offline-first:
 * - Sin internet: acumula en H2 local, pendingSync = true
 * - Con internet: envía todo lo acumulado, marca pendingSync = false
 *
 * DEMO EN VIVO:
 *   docker network disconnect cloud-network edge-processor
 *   → los logs muestran "offline, reintentando..."
 *   docker network connect cloud-network edge-processor
 *   → los logs muestran sincronización de todos los datos acumulados
 */
@Service
public class CloudSyncService {

    private static final Logger log = LoggerFactory.getLogger(CloudSyncService.class);

    private final SensorReadingRepository repository;
    private final MqttClient mqttCloudClient;
    private final ObjectMapper objectMapper;
    
    @Value("${mqtt.cloud.topic.sync}")
    private String syncTopic;

    @Value("${cloud.sync.interval-ms}")
    private long syncIntervalMs;

    public CloudSyncService(SensorReadingRepository repository,
                            @Qualifier("mqttCloudClient") MqttClient mqttCloudClient,
                            ObjectMapper objectMapper
                            ) {
        this.repository = repository;
        this.mqttCloudClient = mqttCloudClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Intenta sincronizar con cloud cada X ms (configurado en application.yml).
     * Si falla, simplemente espera al siguiente ciclo. Los datos no se pierden.
     */
    @Scheduled(fixedDelayString = "${cloud.sync.interval-ms}")
    public void syncWithCloud() {
        List<SensorReading> pending = repository.findByPendingSyncTrue();

        if (pending.isEmpty()) {
            log.debug("🔄 Sync: no hay lecturas pendientes");
            return;
        }

        log.info("🔄 Intentando sincronizar {} lecturas con EMQX cloud...", pending.size());

        // Salida temprana si no hay conexión — igual que antes con RestClientException
        if (!mqttCloudClient.isConnected()) {
            log.warn("📵 Cloud no disponible (modo offline) | {} lecturas pendientes | Reintentando en {}ms",
                    pending.size(), syncIntervalMs);
            return;
        }

        for (SensorReading reading : pending) {
            try {
                MqttMessage message = new MqttMessage(
                        objectMapper.writeValueAsBytes(toDto(reading))
                );
                message.setQos(1);  // EMQX confirma con PUBACK antes de marcar sync

                mqttCloudClient.publish(syncTopic + "/" + reading.getFieldId(), message);

                reading.setPendingSync(false);
                repository.save(reading);

            } catch (MqttException | JsonProcessingException e) {
                log.error("❌ Error publicando lectura {}: {}", reading.getId(), e.getMessage());
                break; // para el ciclo, reintenta todo en el siguiente tick
            }
        }

        log.info("✅ Sincronizadas lecturas con EMQX correctamente");
    }

    /**
     * Convierte la entidad JPA a un DTO simple para enviar a la cloud-api.
     */
    private SensorReadingDto toDto(SensorReading reading) {
        return new SensorReadingDto(
                reading.getId().toString(),  // ← UUID único de H2
                reading.getFieldId(),
                reading.getSensorId(),
                reading.getTemperature(),
                reading.getHumidity(),
                reading.getPh(),
                reading.getStatus(),
                reading.getTimestamp().toString()
        );
    }

    /**
     * DTO para la sincronización con cloud-api.
     * Record de Java 17 → inmutable y sin boilerplate.
     */
    public record SensorReadingDto(
            String messageId,
            String fieldId,
            String sensorId,
            double temperature,
            double humidity,
            double ph,
            String status,
            String timestamp
    ) {}
}