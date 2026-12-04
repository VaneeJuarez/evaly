package com.simulator.exam.controller;

import com.simulator.exam.dto.LevelResponse;
import com.simulator.exam.repository.ExamLevelRepository;
import com.simulator.exam.repository.LevelSectionConfigRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Niveles disponibles con sus secciones y tiempos. */
@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamLevelRepository levels;
    private final LevelSectionConfigRepository sections;

    public ExamController(ExamLevelRepository levels, LevelSectionConfigRepository sections) {
        this.levels = levels;
        this.sections = sections;
    }

    @GetMapping("/levels")
    @Transactional(readOnly = true)
    public List<LevelResponse> levels() {
        return levels.findByActiveTrueOrderByCode().stream().map(level -> {
            List<LevelResponse.SectionInfo> info = sections.findByLevelIdOrderByOrderIndex(level.getId()).stream()
                    .map(s -> new LevelResponse.SectionInfo(s.getSection(), s.getDurationSeconds()))
                    .toList();
            int total = info.stream().mapToInt(LevelResponse.SectionInfo::durationSeconds).sum();
            return new LevelResponse(level.getCode(), level.getName(), level.getDescription(), level.getCefrRange(),
                    info, total);
        }).toList();
    }
}
