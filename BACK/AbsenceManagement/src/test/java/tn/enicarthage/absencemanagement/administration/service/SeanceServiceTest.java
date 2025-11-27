package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.absencemanagement.administration.model.Salle;
import tn.enicarthage.absencemanagement.administration.model.SeanceDTO;
import tn.enicarthage.absencemanagement.administration.model.SeanceInfo;
import tn.enicarthage.absencemanagement.administration.repository.SeanceRepository;
import tn.enicarthage.absencemanagement.enseignants.model.Aceptee;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;
import tn.enicarthage.absencemanagement.enseignants.model.Rattrappage;
import tn.enicarthage.absencemanagement.etudiants.model.Seance;

@ExtendWith(MockitoExtension.class)
class SeanceServiceTest {

    @Mock
    private SeanceRepository seanceRepository;

    @InjectMocks
    private SeanceService seanceService;

    @Test
    void testIsRattrappage() {
        // Given
        int id = 1;
        SeanceInfo info = new SeanceInfo();
        info.setIsRattrapage(Aceptee.oui);
        info.setIdens(10L);
        info.setSalle("S1");

        when(seanceRepository.IsRattrapage(id)).thenReturn(info);

        // When
        SeanceInfo result = seanceService.IsRattrappage(id);

        // Then
        assertNotNull(result);
        assertEquals(Aceptee.oui, result.getIsRattrapage());
        assertEquals(10L, result.getIdens());
        assertEquals("S1", result.getSalle());
        verify(seanceRepository).IsRattrapage(id);
    }

    @Test
    void testGetSeanceById_Success() {
        // Given
        int id = 1;
        Seance seance = new Seance();
        seance.setId(id);
        seance.setMatiere("Math");
        seance.setISrattrappage(Aceptee.non);

        Enseignant ens = new Enseignant();
        ens.setNom("Doe");
        ens.setPrenom("John");
        seance.setEnseignant(ens);

        Salle salle = new Salle();
        salle.setNoSalle("S101");
        seance.setSalle(salle);

        // Optional: Set Rattrapage if needed for coverage
        Rattrappage ratt = new Rattrappage();
        ratt.setId(100L);
        seance.setRattrapage(ratt);

        when(seanceRepository.findById(id)).thenReturn(Optional.of(seance));

        // When
        SeanceDTO result = seanceService.getSeanceById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Math", result.getMatiere());
        assertEquals("Doe", result.getEnseignantNom());
        assertEquals("S101", result.getSalleNumero());
        assertEquals(100L, result.getRattrapageId());

        verify(seanceRepository).findById(id);
    }

    @Test
    void testGetSeanceById_NotFound() {
        // Given
        int id = 999;
        when(seanceRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            seanceService.getSeanceById(id);
        });

        assertEquals("Seance not found with id: " + id, exception.getMessage());
        verify(seanceRepository).findById(id);
    }
}
