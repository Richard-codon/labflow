package com.labflow.backend.service;

import com.labflow.backend.entity.TestExecution;
import com.labflow.backend.repository.TestExecutionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestExecutionServiceTest {

    @Mock
    private TestExecutionRepository repository;

    @InjectMocks
    private TestExecutionService service;

    private TestExecution sample;

    @BeforeEach
    void setUp() {
        sample = new TestExecution();
        sample.setStatus(TestExecution.Status.PASS);
        sample.setExecutedBy("Richard");
    }

    @Test
    void create_forcesIdToNullBeforeSaving() {
        sample.setId(42L);
        when(repository.save(any(TestExecution.class))).thenAnswer(inv -> inv.getArgument(0));

        TestExecution saved = service.create(sample);

        assertNull(saved.getId());
        verify(repository).save(sample);
    }

    @Test
    void findByTestCase_delegatesToRepository() {
        when(repository.findByTestCaseIdOrderByExecutedAtDesc(5L)).thenReturn(List.of(sample));

        List<TestExecution> result = service.findByTestCase(5L);

        assertEquals(1, result.size());
        verify(repository).findByTestCaseIdOrderByExecutedAtDesc(5L);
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
