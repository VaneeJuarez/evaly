package com.simulator.question.repository;

import com.simulator.question.entity.SpeakingTask;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpeakingTaskRepository extends JpaRepository<SpeakingTask, Long> {

    List<SpeakingTask> findByLevelIdAndActiveTrue(Long levelId);
}
