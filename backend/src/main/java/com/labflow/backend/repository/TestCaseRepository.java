package com.labflow.backend.repository;

import com.labflow.backend.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    boolean existsByCode(String code);
}
