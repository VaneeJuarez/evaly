package com.simulator.exam.repository;

import com.simulator.exam.entity.LevelSectionConfig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LevelSectionConfigRepository extends JpaRepository<LevelSectionConfig, Long> {

    List<LevelSectionConfig> findByLevelIdOrderByOrderIndex(Long levelId);
}
