package com.simulator.question.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "speaking_tasks")
public class SpeakingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "level_id", nullable = false)
    private Long levelId;

    @Column(name = "task_number", nullable = false)
    private int taskNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_type", nullable = false, length = 20)
    private SpeakingTaskType taskType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(name = "reading_text", columnDefinition = "TEXT")
    private String readingText;

    @Column(name = "reference_audio_path")
    private String referenceAudioPath;

    @Column(name = "reference_audio_seconds", precision = 7, scale = 2)
    private BigDecimal referenceAudioSeconds;

    @Column(name = "prep_seconds", nullable = false)
    private int prepSeconds;

    @Column(name = "response_seconds", nullable = false)
    private int responseSeconds;

    @Column(length = 500)
    private String keywords;

    @Column(nullable = false)
    private boolean active;

    protected SpeakingTask() {
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Long getLevelId() { return levelId; }
    public int getTaskNumber() { return taskNumber; }
    public SpeakingTaskType getTaskType() { return taskType; }
    public String getPrompt() { return prompt; }
    public String getReadingText() { return readingText; }
    public String getReferenceAudioPath() { return referenceAudioPath; }
    public BigDecimal getReferenceAudioSeconds() { return referenceAudioSeconds; }
    public int getPrepSeconds() { return prepSeconds; }
    public int getResponseSeconds() { return responseSeconds; }
    public String getKeywords() { return keywords; }
    public boolean isActive() { return active; }
}
