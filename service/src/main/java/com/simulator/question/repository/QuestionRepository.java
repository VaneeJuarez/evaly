package com.simulator.question.repository;

import com.simulator.question.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    /** Banco activo del nivel. Excluye preguntas cuyo audio o pasaje esté desactivado. */
    @EntityGraph(attributePaths = {"listeningAudio", "readingPassage"})
    List<Question> findByLevelIdAndActiveTrue(Long levelId);
}
