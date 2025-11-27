package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.absencemanagement.administration.repository.SallesRepository;

@ExtendWith(MockitoExtension.class)
class SalleServiceTest {

    @Mock
    private SallesRepository repo;

    @InjectMocks
    private SalleService service;

    @Test
    void testGetALL_Success() {
        // Given
        when(repo.findAllSalles()).thenReturn(Arrays.asList("S1", "S2"));

        // When
        List<String> result = service.getALL();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("S1"));
        assertTrue(result.contains("S2"));
        verify(repo).findAllSalles();
    }

    @Test
    void testGetALL_Empty() {
        // Given
        when(repo.findAllSalles()).thenReturn(Collections.emptyList());

        // When
        List<String> result = service.getALL();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repo).findAllSalles();
    }
}
