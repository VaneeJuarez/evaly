package com.simulator.attempt.repository;

import com.simulator.attempt.entity.AttemptQuestion;
import com.simulator.exam.entity.Section;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptQuestionRepository extends JpaRepository<AttemptQuestion, Long> {

    @EntityGraph(attributePaths = {"question", "question.listeningAudio", "question.readingPassage"})
    List<AttemptQuestion> findByAttemptIdOrderBySectionAscPositionAsc(Long attemptId);

    @EntityGraph(attributePaths = {"question", "question.listeningAudio", "question.readingPassage"})
    List<AttemptQuestion> findByAttemptIdAndSectionOrderByPosition(Long attemptId, Section section);

    Optional<AttemptQuestion> findByIdAndAttemptId(Long id, Long attemptId);

    boolean existsByAttemptIdAndQuestion_ListeningAudio_Id(Long attemptId, Long listeningAudioId);
}
