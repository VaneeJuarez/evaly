package com.simulator.attempt.dto;

import com.simulator.attempt.entity.AttemptStatus;
import com.simulator.attempt.entity.ExamAttempt;
import com.simulator.exam.entity.Section;
import java.time.Instant;

public record AttemptSummary(Long id, String levelCode, String levelName, AttemptStatus status,
        Section currentSection, Instant startedAt) {

    public static AttemptSummary from(ExamAttempt attempt) {
        return new AttemptSummary(attempt.getId(), attempt.getLevel().getCode(), attempt.getLevel().getName(),
                attempt.getStatus(), attempt.getCurrentSection(), attempt.getStartedAt());
    }
}
