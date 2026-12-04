package com.simulator.attempt.repository;

import com.simulator.attempt.entity.AttemptListeningPlay;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptListeningPlayRepository extends JpaRepository<AttemptListeningPlay, Long> {

    boolean existsByAttemptIdAndListeningAudioId(Long attemptId, Long listeningAudioId);

    List<AttemptListeningPlay> findByAttemptId(Long attemptId);
}
