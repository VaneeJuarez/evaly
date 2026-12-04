package com.simulator.attempt.entity;

public enum AttemptStatus {
    /** El estudiante está presentando el examen. */
    IN_PROGRESS,
    /** Todas las secciones cerraron; falta evaluar Speaking (§6). */
    EVALUATING,
    COMPLETED,
    EVALUATION_ERROR
}
