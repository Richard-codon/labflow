package com.labflow.backend.controller;

import com.labflow.backend.entity.TestCase;
import com.labflow.backend.entity.TestExecution;
import com.labflow.backend.service.TestCaseService;
import com.labflow.backend.service.TestExecutionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/executions")
public class TestExecutionController {

    public record ExecutionRequest(
            @NotNull Long testCaseId,
            @NotNull TestExecution.Status status,
            @NotBlank String executedBy,
            String notes) {}

    private final TestExecutionService executionService;
    private final TestCaseService testCaseService;

    public TestExecutionController(TestExecutionService executionService, TestCaseService testCaseService) {
        this.executionService = executionService;
        this.testCaseService = testCaseService;
    }

    @GetMapping
    public List<TestExecution> list(@RequestParam(required = false) Long testCaseId) {
        return testCaseId != null
                ? executionService.findByTestCase(testCaseId)
                : executionService.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ExecutionRequest request) {
        Optional<TestCase> tcOpt = testCaseService.findById(request.testCaseId());
        if (tcOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("testCaseId " + request.testCaseId() + " not found");
        }
        TestExecution ex = new TestExecution();
        ex.setTestCase(tcOpt.get());
        ex.setStatus(request.status());
        ex.setExecutedBy(request.executedBy());
        ex.setNotes(request.notes());
        TestExecution saved = executionService.create(ex);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return executionService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
