package com.labflow.backend.repository;

import com.labflow.backend.entity.Defect;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DefectRepository extends JpaRepository<Defect, Long> {
    List<Defect> findByStatus(Defect.Status status);
    long countByStatus(Defect.Status status);
}
