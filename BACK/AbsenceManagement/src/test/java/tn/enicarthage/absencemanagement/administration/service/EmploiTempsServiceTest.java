package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.absencemanagement.administration.model.EmploiTempsRowsDTO;
import tn.enicarthage.absencemanagement.administration.repository.EmploiTempsRepository;
import tn.enicarthage.absencemanagement.etudiants.model.Classe;
import tn.enicarthage.absencemanagement.etudiants.model.Groupe;
import tn.enicarthage.absencemanagement.etudiants.model.Specialite;

@ExtendWith(MockitoExtension.class)
class EmploiTempsServiceTest {

    @Mock
    private EmploiTempsRepository repository;

    @InjectMocks
    private EmploiTempsService service;

    @Test
    void testGetTimetableRows() {
        // Given
        Classe classe = Classe.PREMIERE;
        Specialite specialite = Specialite.INFO;
        Groupe groupe = Groupe.A;
        EmploiTempsRowsDTO dto = new EmploiTempsRowsDTO();

        when(repository.findRowsByClasseSpecialiteGroupe(classe, specialite, groupe))
                .thenReturn(Arrays.asList(dto));

        // When
        List<EmploiTempsRowsDTO> result = service.getTimetableRows(classe, specialite, groupe);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findRowsByClasseSpecialiteGroupe(classe, specialite, groupe);
    }

    @Test
    void testGetAllRows() {
        // Given
        EmploiTempsRowsDTO dto = new EmploiTempsRowsDTO();
        when(repository.findAllRows()).thenReturn(Arrays.asList(dto));

        // When
        List<EmploiTempsRowsDTO> result = service.getAllRows();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAllRows();
    }

    @Test
    void testGetAllClasses() {
        // Given
        when(repository.findAllClasses()).thenReturn(Arrays.asList(Classe.PREMIERE, Classe.DEUXIEME));

        // When
        List<String> result = service.getAllClasses();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("PREMIERE"));
        verify(repository).findAllClasses();
    }

    @Test
    void testGetSpecialitesByClasse() {
        // Given
        Classe classe = Classe.PREMIERE;
        when(repository.findSpecialitesByClasse(classe)).thenReturn(Arrays.asList(Specialite.INFO));

        // When
        List<String> result = service.getSpecialitesByClasse(classe);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("INFO", result.get(0));
        verify(repository).findSpecialitesByClasse(classe);
    }

    @Test
    void testGetGroupesByClasseAndSpecialite() {
        // Given
        Classe classe = Classe.PREMIERE;
        Specialite specialite = Specialite.INFO;
        when(repository.findGroupesByClasseAndSpecialite(classe, specialite))
                .thenReturn(Arrays.asList(Groupe.A));

        // When
        List<String> result = service.getGroupesByClasseAndSpecialite(classe, specialite);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("A", result.get(0));
        verify(repository).findGroupesByClasseAndSpecialite(classe, specialite);
    }
}
