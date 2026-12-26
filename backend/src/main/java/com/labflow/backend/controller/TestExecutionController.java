package com.labflow.backend.controller;

import com.labflow.backend.entity.TestCase;
import com.labflow.backend.entity.TestExecution;
import com.labflow.backend.service.TestCaseService;
import com.labflow.backend.service.TestExecutionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpHeaders;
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

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<String> exportCsv() {
        List<TestExecution> executions = executionService.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("id,test_case_code,test_case_title,status,executed_by,executed_at,notes\n");
        for (TestExecution ex : executions) {
            sb.append(ex.getId()).append(',');
            sb.append(escapeCsv(ex.getTestCase().getCode())).append(',');
            sb.append(escapeCsv(ex.getTestCase().getTitle())).append(',');
            sb.append(ex.getStatus()).append(',');
            sb.append(escapeCsv(ex.getExecutedBy())).append(',');
            sb.append(ex.getExecutedAt()).append(',');
            sb.append(escapeCsv(ex.getNotes())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"executions.csv\"")
                .body(sb.toString());
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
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
