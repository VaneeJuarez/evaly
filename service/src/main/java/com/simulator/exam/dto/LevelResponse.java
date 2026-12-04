package com.simulator.exam.dto;

import com.simulator.exam.entity.Section;
import java.util.List;

public record LevelResponse(String code, String name, String description, String cefrRange,
        List<SectionInfo> sections, int totalSeconds) {

    public record SectionInfo(Section section, int durationSeconds) {
    }
}
