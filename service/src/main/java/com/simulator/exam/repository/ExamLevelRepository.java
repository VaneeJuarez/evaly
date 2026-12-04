package com.simulator.exam.repository;

import com.simulator.exam.entity.ExamLevel;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamLevelRepository extends JpaRepository<ExamLevel, Long> {

    List<ExamLevel> findByActiveTrueOrderByCode();

    Optional<ExamLevel> findByCodeAndActiveTrue(String code);
}
