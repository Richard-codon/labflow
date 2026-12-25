package com.labflow.backend.service;

import com.labflow.backend.entity.TestExecution;
import com.labflow.backend.repository.TestExecutionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TestExecutionService {

    private final TestExecutionRepository repository;

    public TestExecutionService(TestExecutionRepository repository) {
        this.repository = repository;
    }

    public List<TestExecution> findAll() {
        return repository.findAll();
    }

    public List<TestExecution> findByTestCase(Long testCaseId) {
        return repository.findByTestCaseIdOrderByExecutedAtDesc(testCaseId);
    }

    public Optional<TestExecution> findById(Long id) {
        return repository.findById(id);
    }

    public TestExecution create(TestExecution execution) {
        execution.setId(null);
        return repository.save(execution);
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
