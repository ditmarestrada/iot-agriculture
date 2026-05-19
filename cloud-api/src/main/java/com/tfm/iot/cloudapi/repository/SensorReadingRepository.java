package com.tfm.iot.cloudapi.repository;

import com.tfm.iot.cloudapi.model.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para lecturas recibidas desde el edge.
 */
@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    boolean existsByMessageId(String messageId);
    
    // Últimas lecturas de una finca concreta
    List<SensorReading> findTop10ByFieldIdOrderByTimestampDesc(String fieldId);

    // Lecturas por estado (NORMAL, ALERT_HUMIDITY, ALERT_TEMPERATURE)
    List<SensorReading> findByStatusOrderByTimestampDesc(String status);

    // Todas ordenadas por fecha descendente
    List<SensorReading> findAllByOrderByTimestampDesc();
}