package com.labflow.backend.service;

import com.labflow.backend.entity.TestCase;
import com.labflow.backend.repository.TestCaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TestCaseService {

    private final TestCaseRepository repository;

    public TestCaseService(TestCaseRepository repository) {
        this.repository = repository;
    }

    public List<TestCase> findAll() {
        return repository.findAll();
    }

    public Optional<TestCase> findById(Long id) {
        return repository.findById(id);
    }

    public TestCase create(TestCase testCase) {
        testCase.setId(null);
        return repository.save(testCase);
    }

    public Optional<TestCase> update(Long id, TestCase updates) {
        return repository.findById(id).map(existing -> {
            existing.setCode(updates.getCode());
            existing.setTitle(updates.getTitle());
            existing.setCategory(updates.getCategory());
            existing.setDescription(updates.getDescription());
            existing.setSteps(updates.getSteps());
            existing.setExpectedResult(updates.getExpectedResult());
            existing.setPriority(updates.getPriority());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
