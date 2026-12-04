package com.simulator.question.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "listening_audios")
public class ListeningAudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "mime_type", nullable = false, length = 50)
    private String mimeType;

    @Column(name = "duration_seconds", nullable = false, precision = 7, scale = 2)
    private BigDecimal durationSeconds;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String transcript;

    @Column(nullable = false)
    private boolean active;

    protected ListeningAudio() {
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getFilePath() { return filePath; }
    public String getMimeType() { return mimeType; }
    public BigDecimal getDurationSeconds() { return durationSeconds; }
    public String getTranscript() { return transcript; }
    public boolean isActive() { return active; }
}
