package com.simulator.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Reglas de tiempo del examen (§7).
 *
 * @param latencyTolerance margen después del límite de una sección para aceptar respuestas (A19)
 * @param uploadWindow     margen para terminar de subir una grabación de Speaking (Q4)
 */
@ConfigurationProperties(prefix = "evaly.exam")
public record ExamProperties(Duration latencyTolerance, Duration uploadWindow) {
}
