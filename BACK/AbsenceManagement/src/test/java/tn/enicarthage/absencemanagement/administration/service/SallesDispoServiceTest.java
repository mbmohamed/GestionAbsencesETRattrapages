package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import tn.enicarthage.absencemanagement.administration.model.EmploiTempsRowsDTO;
import tn.enicarthage.absencemanagement.administration.model.SeanceInfo;
import tn.enicarthage.absencemanagement.administration.repository.EmploiTempsRepository;
import tn.enicarthage.absencemanagement.administration.repository.EnseignantRepository;
import tn.enicarthage.absencemanagement.administration.repository.RattrapageRepository;
import tn.enicarthage.absencemanagement.administration.repository.SallesRepository;
import tn.enicarthage.absencemanagement.administration.repository.SeanceRepository;
import tn.enicarthage.absencemanagement.enseignants.model.Aceptee;
import tn.enicarthage.absencemanagement.enseignants.model.numSeance;
import tn.enicarthage.absencemanagement.etudiants.model.jour;

@ExtendWith(MockitoExtension.class)
class SallesDispoServiceTest {

    private EmploiTempsRepository emploiTempsRepository;
    private SeanceRepository seanceRepository;
    private RattrapageRepository rattrapageRepository;
    private SallesRepository sallesRepository;

    private SallesDispoService sallesDispoService;

    @BeforeEach
    void setup() {
        // Mock Repositories (Interfaces - Safe to mock)
        emploiTempsRepository = mock(EmploiTempsRepository.class);
        seanceRepository = mock(SeanceRepository.class);
        rattrapageRepository = mock(RattrapageRepository.class);
        sallesRepository = mock(SallesRepository.class);

        // Instantiate Real Services with Mocked Repositories
        EmploiTempsService emploiTempsService = new EmploiTempsService(emploiTempsRepository);
        SeanceService seanceService = new SeanceService(seanceRepository);

        RattrapageService rattrapageService = new RattrapageService(
                rattrapageRepository,
                sallesRepository,
                mock(EnseignantRepository.class),
                seanceRepository,
                emploiTempsRepository,
                mock(JavaMailSender.class));

        SalleService salleService = new SalleService(sallesRepository);

        // Instantiate SallesDispoService
        sallesDispoService = new SallesDispoService(
                emploiTempsService,
                seanceService,
                rattrapageService,
                salleService);
    }

    @Test
    void testGetSallesDispo_AllAvailable() {
        // Given
        LocalDate dateS = LocalDate.of(2023, 10, 23); // Monday
        DayOfWeek day = DayOfWeek.MONDAY;
        numSeance numS = numSeance.S1;

        // Mock available rooms
        when(sallesRepository.findAllSalles()).thenReturn(new ArrayList<>(Arrays.asList("S1", "S2", "S3")));

        // Mock EmploiTemps (No sessions)
        when(emploiTempsRepository.findAllRows()).thenReturn(new ArrayList<>());

        // When
        List<String> result = sallesDispoService.getSallesDispo(dateS, day, numS);

        // Then
        assertEquals(3, result.size());
        assertTrue(result.contains("S1"));
    }

    @Test
    void testGetSallesDispo_RoomOccupiedByRegularSession() {
        // Given
        LocalDate dateS = LocalDate.of(2023, 10, 23); // Monday
        DayOfWeek day = DayOfWeek.MONDAY;
        numSeance numS = numSeance.S1;

        // Mock available rooms
        when(sallesRepository.findAllSalles()).thenReturn(new ArrayList<>(Arrays.asList("S1", "S2")));

        // Mock EmploiTemps with one session on Monday S1 in S1
        EmploiTempsRowsDTO row = new EmploiTempsRowsDTO();
        row.setJourr(jour.LUNDI);
        row.setSeance1(100);
        when(emploiTempsRepository.findAllRows()).thenReturn(Arrays.asList(row));

        // Mock Seance Info (Not a rattrapage, so it's a regular session occupying S1)
        SeanceInfo info = new SeanceInfo();
        info.setIsRattrapage(Aceptee.non);
        info.setSalle("S1");
        when(seanceRepository.IsRattrapage(100)).thenReturn(info);

        // When
        List<String> result = sallesDispoService.getSallesDispo(dateS, day, numS);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains("S2"));
        assertFalse(result.contains("S1"));
    }

    @Test
    void testGetSallesDispo_RoomOccupiedByRattrapageOnSameDate() {
        // Given
        LocalDate dateS = LocalDate.of(2023, 10, 23); // Monday
        DayOfWeek day = DayOfWeek.MONDAY;
        numSeance numS = numSeance.S1;

        // Mock available rooms
        when(sallesRepository.findAllSalles()).thenReturn(new ArrayList<>(Arrays.asList("S1", "S2")));

        // Mock EmploiTemps with one session on Monday S1 in S1
        EmploiTempsRowsDTO row = new EmploiTempsRowsDTO();
        row.setJourr(jour.LUNDI);
        row.setSeance1(100);
        when(emploiTempsRepository.findAllRows()).thenReturn(Arrays.asList(row));

        // Mock Seance Info (Is a rattrapage occupying S1)
        SeanceInfo info = new SeanceInfo();
        info.setIsRattrapage(Aceptee.oui);
        info.setSalle("S1");
        when(seanceRepository.IsRattrapage(100)).thenReturn(info);

        // Mock Rattrapage Date (Same date as requested)
        when(rattrapageRepository.findDateAffRattById(100)).thenReturn(dateS);

        // When
        List<String> result = sallesDispoService.getSallesDispo(dateS, day, numS);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains("S2"));
        assertFalse(result.contains("S1"));
    }
}
