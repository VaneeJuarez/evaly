package com.simulator.question.repository;

import com.simulator.question.entity.ListeningAudio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListeningAudioRepository extends JpaRepository<ListeningAudio, Long> {
}
