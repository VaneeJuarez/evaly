package com.simulator.exam.repository;

import com.simulator.exam.entity.LevelPartConfig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LevelPartConfigRepository extends JpaRepository<LevelPartConfig, Long> {

    List<LevelPartConfig> findByLevelIdOrderByOrderIndex(Long levelId);
}
