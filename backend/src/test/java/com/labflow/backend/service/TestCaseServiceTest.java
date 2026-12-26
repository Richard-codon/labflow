package com.labflow.backend.service;

import com.labflow.backend.entity.TestCase;
import com.labflow.backend.repository.TestCaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestCaseServiceTest {

    @Mock
    private TestCaseRepository repository;

    @InjectMocks
    private TestCaseService service;

    private TestCase sample;

    @BeforeEach
    void setUp() {
        sample = new TestCase();
        sample.setCode("TC-001");
        sample.setTitle("Sample");
        sample.setCategory(TestCase.Category.FUNCTIONAL);
        sample.setPriority(TestCase.Priority.MEDIUM);
    }

    @Test
    void findAll_returnsRepositoryList() {
        when(repository.findAll()).thenReturn(List.of(sample));
        List<TestCase> result = service.findAll();
        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void create_forcesIdToNullBeforeSaving() {
        sample.setId(99L);
        when(repository.save(any(TestCase.class))).thenAnswer(inv -> inv.getArgument(0));

        TestCase saved = service.create(sample);

        assertNull(saved.getId(), "create must clear any client-supplied id");
        verify(repository).save(sample);
    }

    @Test
    void update_appliesFieldChangesWhenFound() {
        TestCase existing = new TestCase();
        existing.setId(1L);
        existing.setCode("TC-001");
        existing.setTitle("Old title");

        TestCase updates = new TestCase();
        updates.setCode("TC-001");
        updates.setTitle("New title");
        updates.setCategory(TestCase.Category.REGRESSION);
        updates.setPriority(TestCase.Priority.HIGH);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(TestCase.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<TestCase> result = service.update(1L, updates);

        assertTrue(result.isPresent());
        assertEquals("New title", result.get().getTitle());
        assertEquals(TestCase.Category.REGRESSION, result.get().getCategory());
        assertEquals(TestCase.Priority.HIGH, result.get().getPriority());
    }

    @Test
    void update_returnsEmptyWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<TestCase> result = service.update(99L, sample);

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
