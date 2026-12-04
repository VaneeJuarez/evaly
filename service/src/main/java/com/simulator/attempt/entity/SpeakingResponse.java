package com.simulator.attempt.entity;

import com.simulator.question.entity.SpeakingTask;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Tarea de Speaking seleccionada para un intento. Se crea junto con el intento.
 * Las columnas de grabación y evaluación se mapean en el módulo de Speaking.
 */
@Entity
@Table(name = "speaking_responses")
public class SpeakingResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ExamAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "speaking_task_id", nullable = false)
    private SpeakingTask task;

    @Column(nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "eval_status", nullable = false, length = 20)
    private EvalStatus evalStatus = EvalStatus.NOT_RECORDED;

    protected SpeakingResponse() {
    }

    public SpeakingResponse(ExamAttempt attempt, SpeakingTask task, int position) {
        this.attempt = attempt;
        this.task = task;
        this.position = position;
    }

    /** Al cerrar el intento: lo no grabado queda como NO_RESPONSE y lo subido pasa a la cola (§6.2, A15). */
    public void closeForEvaluation() {
        if (evalStatus == EvalStatus.NOT_RECORDED) {
            evalStatus = EvalStatus.NO_RESPONSE;
        } else if (evalStatus == EvalStatus.UPLOADED) {
            evalStatus = EvalStatus.PENDING;
        }
    }

    public Long getId() { return id; }
    public ExamAttempt getAttempt() { return attempt; }
    public SpeakingTask getTask() { return task; }
    public int getPosition() { return position; }
    public EvalStatus getEvalStatus() { return evalStatus; }
}
