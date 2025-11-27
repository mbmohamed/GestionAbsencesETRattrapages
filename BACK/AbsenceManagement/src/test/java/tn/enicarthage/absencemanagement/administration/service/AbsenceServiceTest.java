package tn.enicarthage.absencemanagement.administration.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.enicarthage.absencemanagement.administration.model.AbsenceDTO;
import tn.enicarthage.absencemanagement.administration.repository.AbsenceRepository;
import tn.enicarthage.absencemanagement.administration.repository.EnseignantRepository;
import tn.enicarthage.absencemanagement.enseignants.model.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour AbsenceService avec Mockito
 * 
 * Tests couvrant:
 * - Récupération des absences (pending, processed, accepted)
 * - Création d'absence
 * - Mise à jour du statut d'acceptation
 * - Récupération par enseignant
 * - Gestion des erreurs et exceptions
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests Unitaires - AbsenceService")
class AbsenceServiceTest {

    // ========== MOCKS ==========
    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    // ========== SYSTEM UNDER TEST ==========
    @InjectMocks
    private AbsenceService absenceService;

    // ========== TEST DATA CONSTANTS ==========
    private static final Long ABSENCE_ID = 1L;
    private static final Long ENSEIGNANT_ID = 100L;
    private static final String ENSEIGNANT_NOM = "Dupont";
    private static final String ENSEIGNANT_PRENOM = "Jean";
    private static final String ENSEIGNANT_GRADE = "Professeur";
    private static final String ENSEIGNANT_TEL = "0612345678";
    private static final LocalDate DATE_DEBUT = LocalDate.of(2025, 11, 27);
    private static final LocalDate DATE_FIN = LocalDate.of(2025, 11, 29);

    // ========== TEST DATA ==========
    private Enseignant enseignant;
    private Absence absence;
    private NewAbsenceRequest validRequest;
    private AbsenceDTO absenceDTO;

    @BeforeEach
    void setUp() {
        // Initialisation de l'enseignant
        enseignant = new Enseignant();
        enseignant.setId(ENSEIGNANT_ID);
        enseignant.setNom(ENSEIGNANT_NOM);
        enseignant.setPrenom(ENSEIGNANT_PRENOM);
        enseignant.setGrade(ENSEIGNANT_GRADE);
        enseignant.setNum_tel(ENSEIGNANT_TEL);
        enseignant.setNbAbsences(0);

        // Initialisation de l'absence
        absence = new Absence();
        absence.setId(ABSENCE_ID);
        absence.setDate_db(Date.valueOf(DATE_DEBUT));
        absence.setDate_fin(Date.valueOf(DATE_FIN));
        absence.setSeancedb(numSeance.S1);
        absence.setSeancefin(numSeance.S2);
        absence.setAcceptee(null);
        absence.setPinned(null);
        absence.setEnseignant(enseignant);

        // Initialisation de la requête valide
        validRequest = new NewAbsenceRequest();
        validRequest.setDateDebut(DATE_DEBUT);
        validRequest.setDateFin(DATE_FIN);
        validRequest.setSeanceDebut(numSeance.S1);
        validRequest.setSeanceFin(numSeance.S2);
        validRequest.setEnseignantId(ENSEIGNANT_ID);

        // Initialisation du DTO
        absenceDTO = new AbsenceDTO(
                ABSENCE_ID,
                Date.valueOf(DATE_DEBUT),
                Date.valueOf(DATE_FIN),
                numSeance.S1,
                numSeance.S2,
                null,
                ENSEIGNANT_ID,
                ENSEIGNANT_NOM,
                ENSEIGNANT_PRENOM,
                ENSEIGNANT_GRADE,
                ENSEIGNANT_TEL,
                0);
    }

    // ========================================
    // TESTS: getAllAbsences()
    // ========================================

    @Test
    @DisplayName("Devrait récupérer toutes les absences en attente avec succès")
    void testGetAllAbsences_Success() {
        // ARRANGE
        List<AbsenceDTO> expectedList = Arrays.asList(absenceDTO);
        when(absenceRepository.findAllWithEnseignant()).thenReturn(expectedList);

        // ACT
        List<AbsenceDTO> result = absenceService.getAllAbsences();

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(absenceDTO, result.get(0));
        verify(absenceRepository, times(1)).findAllWithEnseignant();
    }

    @Test
    @DisplayName("Devrait retourner une liste vide quand aucune absence en attente")
    void testGetAllAbsences_EmptyList() {
        // ARRANGE
        when(absenceRepository.findAllWithEnseignant()).thenReturn(Collections.emptyList());

        // ACT
        List<AbsenceDTO> result = absenceService.getAllAbsences();

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(absenceRepository).findAllWithEnseignant();
    }

    // ========================================
    // TESTS: getAllProcessedAbsences()
    // ========================================

    @Test
    @DisplayName("Devrait récupérer toutes les absences traitées avec succès")
    void testGetAllProcessedAbsences_Success() {
        // ARRANGE
        AbsenceDTO processedDTO = new AbsenceDTO(
                ABSENCE_ID,
                Date.valueOf(DATE_DEBUT),
                Date.valueOf(DATE_FIN),
                numSeance.S1,
                numSeance.S2,
                Aceptee.oui,
                ENSEIGNANT_ID,
                ENSEIGNANT_NOM,
                ENSEIGNANT_PRENOM,
                ENSEIGNANT_GRADE,
                ENSEIGNANT_TEL,
                1);
        List<AbsenceDTO> expectedList = Arrays.asList(processedDTO);
        when(absenceRepository.findAllProcessedWithEnseignant()).thenReturn(expectedList);

        // ACT
        List<AbsenceDTO> result = absenceService.getAllProcessedAbsences();

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Aceptee.oui, result.get(0).getAcceptee());
        verify(absenceRepository).findAllProcessedWithEnseignant();
    }

    // ========================================
    // TESTS: getAllAcceptedAbs()
    // ========================================

    @Test
    @DisplayName("Devrait récupérer toutes les absences acceptées avec succès")
    void testGetAllAcceptedAbs_Success() {
        // ARRANGE
        AbsenceDTO acceptedDTO = new AbsenceDTO(
                ABSENCE_ID,
                Date.valueOf(DATE_DEBUT),
                Date.valueOf(DATE_FIN),
                numSeance.S1,
                numSeance.S2,
                Aceptee.oui,
                ENSEIGNANT_ID,
                ENSEIGNANT_NOM,
                ENSEIGNANT_PRENOM,
                ENSEIGNANT_GRADE,
                ENSEIGNANT_TEL,
                1);
        List<AbsenceDTO> expectedList = Arrays.asList(acceptedDTO);
        when(absenceRepository.findAllAcceptedAbs()).thenReturn(expectedList);

        // ACT
        List<AbsenceDTO> result = absenceService.getAllAcceptedAbs();

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Aceptee.oui, result.get(0).getAcceptee());
        verify(absenceRepository).findAllAcceptedAbs();
    }

    // ========================================
    // TESTS: createAbsence()
    // ========================================

    @Test
    @DisplayName("Devrait créer une absence avec succès")
    void testCreateAbsence_Success() {
        // ARRANGE
        when(enseignantRepository.findById(ENSEIGNANT_ID)).thenReturn(Optional.of(enseignant));
        when(absenceRepository.save(any(Absence.class))).thenAnswer(invocation -> {
            Absence savedAbsence = invocation.getArgument(0);
            savedAbsence.setId(ABSENCE_ID);
            return savedAbsence;
        });

        // ACT
        Long resultId = absenceService.createAbsence(validRequest);

        // ASSERT
        assertNotNull(resultId);
        assertEquals(ABSENCE_ID, resultId);

        // Vérifier les interactions
        verify(enseignantRepository).findById(ENSEIGNANT_ID);

        ArgumentCaptor<Absence> absenceCaptor = ArgumentCaptor.forClass(Absence.class);
        verify(absenceRepository).save(absenceCaptor.capture());

        Absence capturedAbsence = absenceCaptor.getValue();
        assertEquals(Date.valueOf(DATE_DEBUT), capturedAbsence.getDate_db());
        assertEquals(Date.valueOf(DATE_FIN), capturedAbsence.getDate_fin());
        assertEquals(numSeance.S1, capturedAbsence.getSeancedb());
        assertEquals(numSeance.S2, capturedAbsence.getSeancefin());
        assertNull(capturedAbsence.getAcceptee());
        assertNull(capturedAbsence.getPinned());
        assertEquals(enseignant, capturedAbsence.getEnseignant());
    }

    @Test
    @DisplayName("Devrait lancer une exception si l'enseignant n'existe pas")
    void testCreateAbsence_EnseignantNotFound() {
        // ARRANGE
        when(enseignantRepository.findById(ENSEIGNANT_ID)).thenReturn(Optional.empty());

        // ACT & ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceService.createAbsence(validRequest));

        assertTrue(exception.getMessage().contains("Enseignant introuvable"));
        assertTrue(exception.getMessage().contains(ENSEIGNANT_ID.toString()));

        verify(enseignantRepository).findById(ENSEIGNANT_ID);
        verify(absenceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devrait créer une absence avec différentes séances")
    void testCreateAbsence_DifferentSeances() {
        // ARRANGE
        validRequest.setSeanceDebut(numSeance.S3);
        validRequest.setSeanceFin(numSeance.S4);

        when(enseignantRepository.findById(ENSEIGNANT_ID)).thenReturn(Optional.of(enseignant));
        when(absenceRepository.save(any(Absence.class))).thenAnswer(invocation -> {
            Absence savedAbsence = invocation.getArgument(0);
            savedAbsence.setId(ABSENCE_ID);
            return savedAbsence;
        });

        // ACT
        Long resultId = absenceService.createAbsence(validRequest);

        // ASSERT
        assertNotNull(resultId);

        ArgumentCaptor<Absence> captor = ArgumentCaptor.forClass(Absence.class);
        verify(absenceRepository).save(captor.capture());

        assertEquals(numSeance.S3, captor.getValue().getSeancedb());
        assertEquals(numSeance.S4, captor.getValue().getSeancefin());
    }

    // ========================================
    // TESTS: getByEnseignant()
    // ========================================

    @Test
    @DisplayName("Devrait récupérer les absences d'un enseignant avec succès")
    void testGetByEnseignant_Success() {
        // ARRANGE
        List<Absence> absenceList = Arrays.asList(absence);
        when(absenceRepository.findByEnseignant_Id(ENSEIGNANT_ID)).thenReturn(absenceList);

        // ACT
        List<AbsenceDTOENS> result = absenceService.getByEnseignant(ENSEIGNANT_ID);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.size());

        AbsenceDTOENS dto = result.get(0);
        assertEquals(ABSENCE_ID, dto.getId());
        assertEquals(DATE_DEBUT, dto.getDateDebut());
        assertEquals(DATE_FIN, dto.getDateFin());
        assertEquals(numSeance.S1, dto.getSeanceDebut());
        assertEquals(numSeance.S2, dto.getSeanceFin());
        assertNull(dto.getAcceptee());
        assertNull(dto.getPinned());

        verify(absenceRepository).findByEnseignant_Id(ENSEIGNANT_ID);
    }

    @Test
    @DisplayName("Devrait retourner une liste vide si l'enseignant n'a aucune absence")
    void testGetByEnseignant_EmptyList() {
        // ARRANGE
        when(absenceRepository.findByEnseignant_Id(ENSEIGNANT_ID)).thenReturn(Collections.emptyList());

        // ACT
        List<AbsenceDTOENS> result = absenceService.getByEnseignant(ENSEIGNANT_ID);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(absenceRepository).findByEnseignant_Id(ENSEIGNANT_ID);
    }

    @Test
    @DisplayName("Devrait mapper correctement une absence acceptée en DTO")
    void testGetByEnseignant_WithAcceptedStatus() {
        // ARRANGE
        absence.setAcceptee(Aceptee.oui);
        absence.setPinned(Aceptee.non);
        List<Absence> absenceList = Arrays.asList(absence);
        when(absenceRepository.findByEnseignant_Id(ENSEIGNANT_ID)).thenReturn(absenceList);

        // ACT
        List<AbsenceDTOENS> result = absenceService.getByEnseignant(ENSEIGNANT_ID);

        // ASSERT
        assertEquals(1, result.size());
        assertEquals("oui", result.get(0).getAcceptee());
        assertEquals("non", result.get(0).getPinned());
    }

    // ========================================
    // TESTS: updateAbsenceAcceptee()
    // ========================================

    @Test
    @DisplayName("Devrait accepter une absence et incrémenter le compteur de l'enseignant")
    void testUpdateAbsenceAcceptee_AcceptedIncrementCounter() {
        // ARRANGE
        when(absenceRepository.findById(ABSENCE_ID)).thenReturn(Optional.of(absence));
        when(absenceRepository.save(any(Absence.class))).thenReturn(absence);
        when(enseignantRepository.save(any(Enseignant.class))).thenReturn(enseignant);

        int initialNbAbsences = enseignant.getNbAbsences();

        // ACT
        absenceService.updateAbsenceAcceptee(ABSENCE_ID, Aceptee.oui);

        // ASSERT
        verify(absenceRepository).findById(ABSENCE_ID);

        ArgumentCaptor<Absence> absenceCaptor = ArgumentCaptor.forClass(Absence.class);
        verify(absenceRepository).save(absenceCaptor.capture());
        assertEquals(Aceptee.oui, absenceCaptor.getValue().getAcceptee());

        ArgumentCaptor<Enseignant> enseignantCaptor = ArgumentCaptor.forClass(Enseignant.class);
        verify(enseignantRepository).save(enseignantCaptor.capture());
        assertEquals(initialNbAbsences + 1, enseignantCaptor.getValue().getNbAbsences());
    }

    @Test
    @DisplayName("Devrait refuser une absence sans incrémenter le compteur")
    void testUpdateAbsenceAcceptee_RejectedNoIncrement() {
        // ARRANGE
        when(absenceRepository.findById(ABSENCE_ID)).thenReturn(Optional.of(absence));
        when(absenceRepository.save(any(Absence.class))).thenReturn(absence);

        int initialNbAbsences = enseignant.getNbAbsences();

        // ACT
        absenceService.updateAbsenceAcceptee(ABSENCE_ID, Aceptee.non);

        // ASSERT
        ArgumentCaptor<Absence> absenceCaptor = ArgumentCaptor.forClass(Absence.class);
        verify(absenceRepository).save(absenceCaptor.capture());
        assertEquals(Aceptee.non, absenceCaptor.getValue().getAcceptee());

        // Ne devrait PAS sauvegarder l'enseignant
        verify(enseignantRepository, never()).save(any());
        assertEquals(initialNbAbsences, enseignant.getNbAbsences());
    }

    @Test
    @DisplayName("Devrait lancer une exception si l'absence n'existe pas")
    void testUpdateAbsenceAcceptee_AbsenceNotFound() {
        // ARRANGE
        when(absenceRepository.findById(anyLong())).thenReturn(Optional.empty());

        // ACT & ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceService.updateAbsenceAcceptee(999L, Aceptee.oui));

        assertTrue(exception.getMessage().contains("Absence introuvable"));
        verify(absenceRepository, never()).save(any());
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devrait lancer une exception si l'absence n'a pas d'enseignant associé")
    void testUpdateAbsenceAcceptee_NoEnseignant() {
        // ARRANGE
        absence.setEnseignant(null);
        when(absenceRepository.findById(ABSENCE_ID)).thenReturn(Optional.of(absence));

        // ACT & ASSERT
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceService.updateAbsenceAcceptee(ABSENCE_ID, Aceptee.oui));

        assertTrue(exception.getMessage().contains("Enseignant non associé"));
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devrait accepter plusieurs absences pour le même enseignant")
    void testUpdateAbsenceAcceptee_MultipleAcceptedAbsences() {
        // ARRANGE
        enseignant.setNbAbsences(5); // Déjà 5 absences
        when(absenceRepository.findById(ABSENCE_ID)).thenReturn(Optional.of(absence));
        when(absenceRepository.save(any(Absence.class))).thenReturn(absence);
        when(enseignantRepository.save(any(Enseignant.class))).thenReturn(enseignant);

        // ACT
        absenceService.updateAbsenceAcceptee(ABSENCE_ID, Aceptee.oui);

        // ASSERT
        ArgumentCaptor<Enseignant> captor = ArgumentCaptor.forClass(Enseignant.class);
        verify(enseignantRepository).save(captor.capture());
        assertEquals(6, captor.getValue().getNbAbsences());
    }

    // ========================================
    // TESTS: Cas Limites et Edge Cases
    // ========================================

    @Test
    @DisplayName("Devrait gérer une absence avec dates identiques")
    void testCreateAbsence_SameStartEndDate() {
        // ARRANGE
        validRequest.setDateDebut(DATE_DEBUT);
        validRequest.setDateFin(DATE_DEBUT);

        when(enseignantRepository.findById(ENSEIGNANT_ID)).thenReturn(Optional.of(enseignant));
        when(absenceRepository.save(any(Absence.class))).thenAnswer(invocation -> {
            Absence saved = invocation.getArgument(0);
            saved.setId(ABSENCE_ID);
            return saved;
        });

        // ACT
        Long resultId = absenceService.createAbsence(validRequest);

        // ASSERT
        assertNotNull(resultId);

        ArgumentCaptor<Absence> captor = ArgumentCaptor.forClass(Absence.class);
        verify(absenceRepository).save(captor.capture());
        assertEquals(captor.getValue().getDate_db(), captor.getValue().getDate_fin());
    }
}
