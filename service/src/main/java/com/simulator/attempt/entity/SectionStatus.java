package com.simulator.attempt.entity;

public enum SectionStatus {
    PENDING, IN_PROGRESS,
    /** Cerrada por el estudiante o por el frontend al llegar a 0. */
    FINISHED,
    /** Cerrada por el servidor al pasar el límite más la tolerancia. */
    EXPIRED;

    public boolean isClosed() {
        return this == FINISHED || this == EXPIRED;
    }
}
