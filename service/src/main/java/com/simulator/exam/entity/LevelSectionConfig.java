package com.simulator.exam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Orden y duración de cada sección por nivel (§7.2, valores provisionales). */
@Entity
@Table(name = "level_section_config")
public class LevelSectionConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "level_id", nullable = false)
    private Long levelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Section section;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    protected LevelSectionConfig() {
    }

    public Long getLevelId() { return levelId; }
    public Section getSection() { return section; }
    public int getOrderIndex() { return orderIndex; }
    public int getDurationSeconds() { return durationSeconds; }
}
