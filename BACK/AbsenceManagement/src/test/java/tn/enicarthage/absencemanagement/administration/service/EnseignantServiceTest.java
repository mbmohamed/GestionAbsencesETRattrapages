package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.absencemanagement.administration.model.EnseignantDTO;
import tn.enicarthage.absencemanagement.administration.repository.EnseignantRepository;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceTest {

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private EnseignantService enseignantService;

    @Test
    void testGetAllEnseignants_Success() {
        // Given
        Enseignant ens1 = new Enseignant();
        ens1.setId(1L);
        Enseignant ens2 = new Enseignant();
        ens2.setId(2L);
        when(enseignantRepository.findAll()).thenReturn(Arrays.asList(ens1, ens2));

        // When
        List<Enseignant> result = enseignantService.getAllEnseignants();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(enseignantRepository).findAll();
    }

    @Test
    void testGetAllEnseignants_EmptyList() {
        // Given
        when(enseignantRepository.findAll()).thenReturn(Collections.emptyList());

        // When
        List<Enseignant> result = enseignantService.getAllEnseignants();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(enseignantRepository).findAll();
    }

    @Test
    void testFindByEmail_Success() {
        // Given
        String email = "test@example.com";
        Enseignant ens = new Enseignant();
        ens.setId(1L);
        ens.setEmail(email);
        ens.setNom("Doe");
        ens.setPrenom("John");

        when(enseignantRepository.findByEmail(email)).thenReturn(Optional.of(ens));

        // When
        EnseignantDTO result = enseignantService.findByEmail(email);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("Doe", result.getNom());
        verify(enseignantRepository).findByEmail(email);
    }

    @Test
    void testFindByEmail_NotFound() {
        // Given
        String email = "unknown@example.com";
        when(enseignantRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When
        EnseignantDTO result = enseignantService.findByEmail(email);

        // Then
        assertNull(result);
        verify(enseignantRepository).findByEmail(email);
    }
}
