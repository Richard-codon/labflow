package com.labflow.backend.controller;

import com.labflow.backend.entity.Defect;
import com.labflow.backend.service.DefectService;
import com.labflow.backend.service.TestCaseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/defects")
public class DefectController {

    public record DefectRequest(
            @NotBlank String title,
            String description,
            @NotNull Defect.Severity severity,
            @NotNull Defect.Priority priority,
            @NotNull Defect.Status status,
            Long testCaseId) {}

    private final DefectService defectService;
    private final TestCaseService testCaseService;

    public DefectController(DefectService defectService, TestCaseService testCaseService) {
        this.defectService = defectService;
        this.testCaseService = testCaseService;
    }

    @GetMapping
    public List<Defect> list() {
        return defectService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Defect> get(@PathVariable Long id) {
        return defectService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Defect> create(@Valid @RequestBody DefectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(defectService.create(fromRequest(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Defect> update(@PathVariable Long id, @Valid @RequestBody DefectRequest request) {
        return defectService.update(id, fromRequest(request))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return defectService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private Defect fromRequest(DefectRequest request) {
        Defect defect = new Defect();
        defect.setTitle(request.title());
        defect.setDescription(request.description());
        defect.setSeverity(request.severity());
        defect.setPriority(request.priority());
        defect.setStatus(request.status());
        if (request.testCaseId() != null) {
            testCaseService.findById(request.testCaseId()).ifPresent(defect::setTestCase);
        }
        return defect;
    }
}
