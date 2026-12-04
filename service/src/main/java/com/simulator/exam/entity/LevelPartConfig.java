package com.simulator.exam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Cuántas unidades de cada parte lleva un examen del nivel (§4.1, valores provisionales). */
@Entity
@Table(name = "level_part_config")
public class LevelPartConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "level_id", nullable = false)
    private Long levelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Part part;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Column(name = "unit_count", nullable = false)
    private int unitCount;

    protected LevelPartConfig() {
    }

    public LevelPartConfig(Long levelId, Part part, int orderIndex, int unitCount) {
        this.levelId = levelId;
        this.part = part;
        this.orderIndex = orderIndex;
        this.unitCount = unitCount;
    }

    public Long getLevelId() { return levelId; }
    public Part getPart() { return part; }
    public int getOrderIndex() { return orderIndex; }
    public int getUnitCount() { return unitCount; }
}
