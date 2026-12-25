package com.labflow.backend.repository;

import com.labflow.backend.entity.TestExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestExecutionRepository extends JpaRepository<TestExecution, Long> {
    List<TestExecution> findByTestCaseIdOrderByExecutedAtDesc(Long testCaseId);
    long countByStatus(TestExecution.Status status);
}
