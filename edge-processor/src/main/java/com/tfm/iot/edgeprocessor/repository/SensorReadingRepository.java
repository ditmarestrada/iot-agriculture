package com.tfm.iot.edgeprocessor.repository;

import com.tfm.iot.edgeprocessor.model.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para persistencia local de lecturas en H2.
 * Permite recuperar las lecturas pendientes de sincronizar con cloud.
 */
@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    // Lecturas pendientes de sincronizar con la nube
    List<SensorReading> findByPendingSyncTrue();

    // Lecturas ya sincronizadas
    List<SensorReading> findByPendingSyncFalse();

    // Últimas lecturas de una finca concreta
    List<SensorReading> findTop10ByFieldIdOrderByTimestampDesc(String fieldId);
}
 