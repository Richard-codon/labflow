package com.labflow.backend.controller;

import com.labflow.backend.entity.Defect;
import com.labflow.backend.entity.TestExecution;
import com.labflow.backend.repository.DefectRepository;
import com.labflow.backend.repository.TestCaseRepository;
import com.labflow.backend.repository.TestExecutionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TestCaseRepository testCaseRepository;
    private final TestExecutionRepository testExecutionRepository;
    private final DefectRepository defectRepository;

    public DashboardController(TestCaseRepository testCaseRepository,
                               TestExecutionRepository testExecutionRepository,
                               DefectRepository defectRepository) {
        this.testCaseRepository = testCaseRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.defectRepository = defectRepository;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long totalTestCases = testCaseRepository.count();
        long totalExecutions = testExecutionRepository.count();
        long passed = testExecutionRepository.countByStatus(TestExecution.Status.PASS);
        long failed = testExecutionRepository.countByStatus(TestExecution.Status.FAIL);
        long blocked = testExecutionRepository.countByStatus(TestExecution.Status.BLOCKED);
        double passRate = totalExecutions == 0 ? 0.0 : (double) passed / totalExecutions * 100.0;
        long openDefects = defectRepository.countByStatus(Defect.Status.OPEN)
                + defectRepository.countByStatus(Defect.Status.IN_PROGRESS);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTestCases", totalTestCases);
        stats.put("totalExecutions", totalExecutions);
        stats.put("passed", passed);
        stats.put("failed", failed);
        stats.put("blocked", blocked);
        stats.put("passRate", Math.round(passRate * 10.0) / 10.0);
        stats.put("openDefects", openDefects);
        return stats;
    }
}
