package com.simulator.attempt.entity;

import com.simulator.exam.entity.Section;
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
import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "attempt_sections")
public class AttemptSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ExamAttempt attempt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Section section;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SectionStatus status = SectionStatus.PENDING;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "deadline_at")
    private Instant deadlineAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    protected AttemptSection() {
    }

    AttemptSection(ExamAttempt attempt, Section section, int orderIndex, int durationSeconds) {
        this.attempt = attempt;
        this.section = section;
        this.orderIndex = orderIndex;
        this.durationSeconds = durationSeconds;
    }

    /** El servidor fija el límite al iniciar la sección; recargar la página no lo cambia (§7.1). */
    public void start(Instant now) {
        status = SectionStatus.IN_PROGRESS;
        startedAt = now;
        deadlineAt = now.plusSeconds(durationSeconds);
    }

    /** Una respuesta solo se acepta con la sección abierta y antes del límite más la tolerancia. */
    public boolean acceptsAnswersAt(Instant now, Duration tolerance) {
        return status == SectionStatus.IN_PROGRESS && !now.isAfter(deadlineAt.plus(tolerance));
    }

    public boolean isOverdue(Instant now, Duration tolerance) {
        return status == SectionStatus.IN_PROGRESS && now.isAfter(deadlineAt.plus(tolerance));
    }

    public void finish(Instant now) {
        status = SectionStatus.FINISHED;
        finishedAt = now;
    }

    public void expire() {
        status = SectionStatus.EXPIRED;
        finishedAt = deadlineAt;
    }

    public Long getId() { return id; }
    public ExamAttempt getAttempt() { return attempt; }
    public Section getSection() { return section; }
    public int getOrderIndex() { return orderIndex; }
    public SectionStatus getStatus() { return status; }
    public int getDurationSeconds() { return durationSeconds; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getDeadlineAt() { return deadlineAt; }
    public Instant getFinishedAt() { return finishedAt; }
}
