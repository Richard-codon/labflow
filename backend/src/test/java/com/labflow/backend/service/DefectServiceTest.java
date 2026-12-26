package com.labflow.backend.service;

import com.labflow.backend.entity.Defect;
import com.labflow.backend.repository.DefectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefectServiceTest {

    @Mock
    private DefectRepository repository;

    @InjectMocks
    private DefectService service;

    private Defect sample;

    @BeforeEach
    void setUp() {
        sample = new Defect();
        sample.setTitle("Sample defect");
        sample.setSeverity(Defect.Severity.HIGH);
        sample.setPriority(Defect.Priority.MEDIUM);
        sample.setStatus(Defect.Status.OPEN);
    }

    @Test
    void create_forcesIdToNullBeforeSaving() {
        sample.setId(99L);
        when(repository.save(any(Defect.class))).thenAnswer(inv -> inv.getArgument(0));

        Defect saved = service.create(sample);

        assertNull(saved.getId());
        verify(repository).save(sample);
    }

    @Test
    void update_appliesFieldChangesWhenFound() {
        Defect existing = new Defect();
        existing.setId(1L);
        existing.setTitle("Old title");
        existing.setStatus(Defect.Status.OPEN);

        Defect updates = new Defect();
        updates.setTitle("New title");
        updates.setSeverity(Defect.Severity.CRITICAL);
        updates.setPriority(Defect.Priority.HIGH);
        updates.setStatus(Defect.Status.RESOLVED);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Defect.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Defect> result = service.update(1L, updates);

        assertTrue(result.isPresent());
        assertEquals("New title", result.get().getTitle());
        assertEquals(Defect.Severity.CRITICAL, result.get().getSeverity());
        assertEquals(Defect.Status.RESOLVED, result.get().getStatus());
    }

    @Test
    void update_returnsEmptyWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<Defect> result = service.update(99L, sample);

        assertTrue(result.isEmpty());
        verify(repository, never()).save(any());
    }

    @Test
    void delete_returnsTrueWhenFound() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.delete(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_returnsFalseWhenNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.delete(99L));
        verify(repository, never()).deleteById(any());
    }
}
