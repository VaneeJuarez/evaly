package com.simulator.attempt.repository;

import com.simulator.attempt.entity.SpeakingResponse;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpeakingResponseRepository extends JpaRepository<SpeakingResponse, Long> {

    @EntityGraph(attributePaths = {"task"})
    List<SpeakingResponse> findByAttemptIdOrderByPosition(Long attemptId);
}
