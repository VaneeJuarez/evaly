package com.simulator.attempt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Registro de que un audio de Listening ya se entregó en un intento (reproducción única, A9). */
@Entity
@Table(name = "attempt_listening_plays")
public class AttemptListeningPlay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    @Column(name = "listening_audio_id", nullable = false)
    private Long listeningAudioId;

    @Column(name = "served_at", nullable = false)
    private Instant servedAt;

    protected AttemptListeningPlay() {
    }

    public AttemptListeningPlay(Long attemptId, Long listeningAudioId, Instant servedAt) {
        this.attemptId = attemptId;
        this.listeningAudioId = listeningAudioId;
        this.servedAt = servedAt;
    }

    public Long getListeningAudioId() { return listeningAudioId; }
}
