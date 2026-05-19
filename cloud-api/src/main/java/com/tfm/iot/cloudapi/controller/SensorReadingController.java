package com.tfm.iot.cloudapi.controller;

import com.tfm.iot.cloudapi.model.SensorReading;
import com.tfm.iot.cloudapi.service.SensorReadingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST de la Cloud API.
 *
 * Endpoints:
 *   POST /api/lecturas        ← recibe datos sincronizados desde el edge(DEPRECATED)
 *   GET  /api/lecturas        ← devuelve todas las lecturas al dashboard
 *   GET  /api/lecturas/{fieldId} ← lecturas de una finca concreta
 *   GET  /api/alertas         ← solo lecturas con alertas
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SensorReadingController {

    private static final Logger log = LoggerFactory.getLogger(SensorReadingController.class);

    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    /**
     * Devuelve todas las lecturas ordenadas por fecha.
     * El dashboard llama a este endpoint cada 3 segundos.
     */
    @GetMapping("/lecturas")
    public ResponseEntity<List<SensorReading>> getAllLecturas() {
        return ResponseEntity.ok(service.findAll());
    }

    /**
     * Devuelve las últimas 10 lecturas de una finca concreta.
     */
    @GetMapping("/lecturas/{fieldId}")
    public ResponseEntity<List<SensorReading>> getLecturasByField(
            @PathVariable String fieldId) {
        return ResponseEntity.ok(service.findByFieldId(fieldId));
    }

    /**
     * Devuelve solo las lecturas con alertas.
     * Útil para el panel de alertas del dashboard.
     */
    @GetMapping("/alertas")
    public ResponseEntity<List<SensorReading>> getAlertas() {
        return ResponseEntity.ok(service.findAlerts());
    }
}