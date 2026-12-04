package com.simulator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Parámetros provisionales de Speaking (§7.3). */
@ConfigurationProperties(prefix = "evaly.speaking")
public record SpeakingProperties(ReadAloud readAloud) {

    /**
     * Tiempo de respuesta de Read Aloud: clamp(redondear_hacia_arriba(d × factor, roundTo), minSeconds, maxSeconds),
     * donde d es la duración del audio de referencia.
     */
    public record ReadAloud(double factor, int minSeconds, int maxSeconds, int roundTo) {

        public int responseSeconds(double referenceSeconds) {
            int raw = (int) Math.ceil(referenceSeconds * factor);
            int rounded = ((raw + roundTo - 1) / roundTo) * roundTo;
            return Math.max(minSeconds, Math.min(maxSeconds, rounded));
        }
    }
}
