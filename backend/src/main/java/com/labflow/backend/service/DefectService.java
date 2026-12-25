package com.labflow.backend.service;

import com.labflow.backend.entity.Defect;
import com.labflow.backend.repository.DefectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DefectService {

    private final DefectRepository repository;

    public DefectService(DefectRepository repository) {
        this.repository = repository;
    }

    public List<Defect> findAll() {
        return repository.findAll();
    }

    public Optional<Defect> findById(Long id) {
        return repository.findById(id);
    }

    public Defect create(Defect defect) {
        defect.setId(null);
        return repository.save(defect);
    }

    public Optional<Defect> update(Long id, Defect updates) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(updates.getTitle());
            existing.setDescription(updates.getDescription());
            existing.setSeverity(updates.getSeverity());
            existing.setPriority(updates.getPriority());
            existing.setStatus(updates.getStatus());
            existing.setTestCase(updates.getTestCase());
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
