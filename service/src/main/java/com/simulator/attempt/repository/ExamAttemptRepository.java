package com.simulator.attempt.repository;

import com.simulator.attempt.entity.AttemptStatus;
import com.simulator.attempt.entity.ExamAttempt;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    @EntityGraph(attributePaths = {"sections", "level"})
    Optional<ExamAttempt> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"level"})
    Optional<ExamAttempt> findFirstByUserIdAndStatus(Long userId, AttemptStatus status);

    /** El intento inmediatamente anterior del estudiante en el nivel (A20). */
    Optional<ExamAttempt> findFirstByUserIdAndLevelIdOrderByStartedAtDescIdDesc(Long userId, Long levelId);
}
