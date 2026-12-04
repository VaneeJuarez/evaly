package com.simulator.attempt.dto;

import com.simulator.attempt.entity.AttemptStatus;
import com.simulator.attempt.entity.EvalStatus;
import com.simulator.attempt.entity.SectionStatus;
import com.simulator.exam.entity.Part;
import com.simulator.exam.entity.Section;
import com.simulator.question.entity.SpeakingTaskType;
import java.time.Instant;
import java.util.List;

/**
 * Estado del intento y sección actual. Si el intento ya no está en curso, {@code section} es null.
 * Nunca incluye respuestas correctas ni explicaciones (A7).
 */
public record CurrentSectionResponse(Long attemptId, String levelCode, AttemptStatus attemptStatus,
        SectionState section) {

    public record SectionState(Section section, int index, int total, SectionStatus status,
            Instant startedAt, Instant deadlineAt, Instant serverTime,
            List<QuestionGroup> groups, List<SpeakingTaskView> speakingTasks) {
    }

    /** Preguntas que comparten audio o pasaje se entregan juntas (README §6). */
    public record QuestionGroup(GroupKind kind, Part part, AudioInfo audio, PassageInfo passage,
            List<QuestionView> questions) {
    }

    public enum GroupKind { AUDIO, PASSAGE, SINGLE }

    public record AudioInfo(Long id, boolean played) {
    }

    public record PassageInfo(Long id, String title, String content) {
    }

    public record QuestionView(Long id, int position, String type, String stem, List<OptionView> options,
            Long selectedOptionId) {
    }

    public record OptionView(Long id, String text) {
    }

    public record SpeakingTaskView(Long responseId, int position, int taskNumber, SpeakingTaskType type,
            String prompt, String readingText, boolean hasReferenceAudio, Double referenceAudioSeconds,
            int prepSeconds, int responseSeconds, EvalStatus status) {
    }
}
