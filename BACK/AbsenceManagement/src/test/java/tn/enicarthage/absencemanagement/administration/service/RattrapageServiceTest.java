package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import tn.enicarthage.absencemanagement.administration.model.ProcessedRattrapageDTO;
import tn.enicarthage.absencemanagement.administration.model.RattrapageDTO;
import tn.enicarthage.absencemanagement.administration.model.Salle;
import tn.enicarthage.absencemanagement.administration.repository.EmploiTempsRepository;
import tn.enicarthage.absencemanagement.administration.repository.EnseignantRepository;
import tn.enicarthage.absencemanagement.administration.repository.RattrapageRepository;
import tn.enicarthage.absencemanagement.administration.repository.SallesRepository;
import tn.enicarthage.absencemanagement.administration.repository.SeanceRepository;
import tn.enicarthage.absencemanagement.enseignants.model.Aceptee;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;
import tn.enicarthage.absencemanagement.enseignants.model.NewRattrapageRequest;
import tn.enicarthage.absencemanagement.enseignants.model.RattrapageDTOENS;
import tn.enicarthage.absencemanagement.enseignants.model.Rattrappage;
import tn.enicarthage.absencemanagement.enseignants.model.numSeance;
import tn.enicarthage.absencemanagement.etudiants.model.Classe;
import tn.enicarthage.absencemanagement.etudiants.model.EmploiTemps;
import tn.enicarthage.absencemanagement.etudiants.model.EmploiTempsId;
import tn.enicarthage.absencemanagement.etudiants.model.Groupe;
import tn.enicarthage.absencemanagement.etudiants.model.Seance;
import tn.enicarthage.absencemanagement.etudiants.model.Seances;
import tn.enicarthage.absencemanagement.etudiants.model.Specialite;

@ExtendWith(MockitoExtension.class)
class RattrapageServiceTest {

    @Mock
    private RattrapageRepository rattrapageRepository;
    @Mock
    private SallesRepository salleRepo;
    @Mock
    private EnseignantRepository enseignantRepo;
    @Mock
    private SeanceRepository seanceRepo;
    @Mock
    private EmploiTempsRepository emploiTempsRepo;
    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private RattrapageService rattrapageService;

    @Test
    void testGetAllRattrapages() {
        // Given
        RattrapageDTO dto = new RattrapageDTO();
        when(rattrapageRepository.findAllWithEnseignant()).thenReturn(Arrays.asList(dto));

        // When
        List<RattrapageDTO> result = rattrapageService.getAllRattrapages();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(rattrapageRepository).findAllWithEnseignant();
    }

    @Test
    void testGetDateAffRatt() {
        // Given
        int id = 1;
        LocalDate date = LocalDate.now();
        when(rattrapageRepository.findDateAffRattById(id)).thenReturn(date);

        // When
        LocalDate result = rattrapageService.getDateAffRatt(id);

        // Then
        assertEquals(date, result);
    }

    @Test
    void testGetAllProcessedRattrapages() {
        // Given
        ProcessedRattrapageDTO dto = new ProcessedRattrapageDTO();
        when(rattrapageRepository.findAllProcessedWithEnseignant()).thenReturn(Arrays.asList(dto));

        // When
        List<ProcessedRattrapageDTO> result = rattrapageService.getAllProcessedRattrapages();

        // Then
        assertEquals(1, result.size());
        verify(rattrapageRepository).findAllProcessedWithEnseignant();
    }

    @Test
    void testGetAllAcceptedRatt() {
        // Given
        ProcessedRattrapageDTO dto = new ProcessedRattrapageDTO();
        when(rattrapageRepository.findAllAcceptedRatt()).thenReturn(Arrays.asList(dto));

        // When
        List<ProcessedRattrapageDTO> result = rattrapageService.getAllAcceptedRatt();

        // Then
        assertEquals(1, result.size());
        verify(rattrapageRepository).findAllAcceptedRatt();
    }

    @Test
    void testAccepterEtCreerSeance_Success() {
        // Given
        Long rattrId = 1L;
        String salleId = "S1";
        Long enseignantId = 1L;
        LocalDate dateAff = LocalDate.of(2023, 10, 23); // Monday
        numSeance seanceAff = numSeance.S1;

        Rattrappage ratt = new Rattrappage();
        ratt.setId(rattrId);
        ratt.setMatiere("Math");
        ratt.setClasse(Classe.PREMIERE);
        ratt.setSpecialite(Specialite.INFO);
        ratt.setGroupe(Groupe.A);

        Salle salle = new Salle();
        salle.setNoSalle(salleId);

        Enseignant ens = new Enseignant();
        ens.setId(enseignantId);
        ens.setNom("Doe");
        ens.setPrenom("John");

        EmploiTemps et = new EmploiTemps();
        Seances seances = new Seances();
        et.setSeances(seances);

        when(rattrapageRepository.findById(rattrId)).thenReturn(Optional.of(ratt));
        when(salleRepo.findById(salleId)).thenReturn(Optional.of(salle));
        when(enseignantRepo.findById(enseignantId)).thenReturn(Optional.of(ens));
        when(emploiTempsRepo.findById(any(EmploiTempsId.class))).thenReturn(Optional.of(et));

        // Use real MimeMessage to avoid mocking issues
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((jakarta.mail.Session) null));

        // When
        rattrapageService.accepterEtCreerSeance(rattrId, dateAff, seanceAff, salleId, enseignantId);

        // Then
        verify(rattrapageRepository).save(ratt);
        assertEquals(Aceptee.oui, ratt.getAcceptee());
        assertEquals(dateAff, ratt.getDate_aff());
        assertEquals(seanceAff, ratt.getSeanceAff());
        assertEquals(salle, ratt.getSalle());
        assertEquals(ens, ratt.getEnseignant());

        verify(seanceRepo).save(any(Seance.class));
        verify(emploiTempsRepo).save(et);
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void testAccepterEtCreerSeance_RattrapageNotFound() {
        // Given
        Long rattrId = 1L;
        when(rattrapageRepository.findById(rattrId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> rattrapageService.accepterEtCreerSeance(rattrId, LocalDate.now(), numSeance.S1, "S1", 1L));
    }

    @Test
    void testAccepterEtCreerSeance_SalleNotFound() {
        // Given
        Long rattrId = 1L;
        String salleId = "S1";
        Rattrappage ratt = new Rattrappage();
        when(rattrapageRepository.findById(rattrId)).thenReturn(Optional.of(ratt));
        when(salleRepo.findById(salleId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> rattrapageService.accepterEtCreerSeance(rattrId, LocalDate.now(), numSeance.S1, salleId, 1L));
    }

    @Test
    void testAccepterEtCreerSeance_EnseignantNotFound() {
        // Given
        Long rattrId = 1L;
        String salleId = "S1";
        Long enseignantId = 1L;
        Rattrappage ratt = new Rattrappage();
        Salle salle = new Salle();
        when(rattrapageRepository.findById(rattrId)).thenReturn(Optional.of(ratt));
        when(salleRepo.findById(salleId)).thenReturn(Optional.of(salle));
        when(enseignantRepo.findById(enseignantId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> rattrapageService.accepterEtCreerSeance(rattrId,
                LocalDate.now(), numSeance.S1, salleId, enseignantId));
    }

    @Test
    void testRejeterRattrapage_Success() {
        // Given
        Long id = 1L;
        Rattrappage ratt = new Rattrappage();
        when(rattrapageRepository.findById(id)).thenReturn(Optional.of(ratt));

        // When
        rattrapageService.rejeterRattrapage(id);

        // Then
        assertEquals(Aceptee.non, ratt.getAcceptee());
        verify(rattrapageRepository).save(ratt);
    }

    @Test
    void testRejeterRattrapage_NotFound() {
        // Given
        Long id = 1L;
        when(rattrapageRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> rattrapageService.rejeterRattrapage(id));
    }

    @Test
    void testCreateRattrapage_Success() {
        // Given
        NewRattrapageRequest req = new NewRattrapageRequest();
        req.setDateDebut(LocalDate.now());
        req.setDateFin(LocalDate.now().plusDays(1));
        req.setMatiere("Math");
        req.setEnseignantId(1L);

        Enseignant ens = new Enseignant();
        when(enseignantRepo.findById(1L)).thenReturn(Optional.of(ens));

        Rattrappage savedRatt = new Rattrappage();
        savedRatt.setId(10L);
        when(rattrapageRepository.save(any(Rattrappage.class))).thenReturn(savedRatt);

        // When
        Long result = rattrapageService.createRattrapage(req);

        // Then
        assertEquals(10L, result);
        verify(rattrapageRepository).save(any(Rattrappage.class));
    }

    @Test
    void testCreateRattrapage_EnseignantNotFound() {
        // Given
        NewRattrapageRequest req = new NewRattrapageRequest();
        req.setEnseignantId(1L);
        req.setDateDebut(LocalDate.now()); // Fix NPE
        req.setDateFin(LocalDate.now().plusDays(1)); // Fix NPE

        when(enseignantRepo.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> rattrapageService.createRattrapage(req));
    }

    @Test
    void testGetByEnseignant() {
        // Given
        Long ensId = 1L;
        Rattrappage ratt = new Rattrappage();
        ratt.setId(1L);
        ratt.setDate_db(Date.valueOf(LocalDate.now()));
        ratt.setDate_fin(Date.valueOf(LocalDate.now()));

        when(rattrapageRepository.findByEnseignant_Id(ensId)).thenReturn(Arrays.asList(ratt));

        // When
        List<RattrapageDTOENS> result = rattrapageService.getByEnseignant(ensId);

        // Then
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }
}
