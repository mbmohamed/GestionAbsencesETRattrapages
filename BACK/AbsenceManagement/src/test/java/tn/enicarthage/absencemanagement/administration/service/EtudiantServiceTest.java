package tn.enicarthage.absencemanagement.administration.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.enicarthage.absencemanagement.administration.model.EtudiantDTO;
import tn.enicarthage.absencemanagement.administration.repository.StudentRepository;
import tn.enicarthage.absencemanagement.etudiants.model.Classe;
import tn.enicarthage.absencemanagement.etudiants.model.Etudiant;
import tn.enicarthage.absencemanagement.etudiants.model.Groupe;
import tn.enicarthage.absencemanagement.etudiants.model.Specialite;

import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Active Mockito
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository; // La dépendance simulée

    @InjectMocks
    private StudentService studentService; // Le service à tester

    // --- TEST 1 : Récupérer tout le monde ---
    @Test
    void shouldReturnAllStudents() {
        // ARRANGE (Préparation)
        List<Etudiant> mockList = new ArrayList<>();
        mockList.add(new Etudiant()); // Ajout d'un étudiant vide pour l'exemple
        when(studentRepository.findAll()).thenReturn(mockList);

        // ACT (Action)
        List<Etudiant> result = studentService.getAllStudents();

        // ASSERT (Vérification)
        assertEquals(1, result.size());
        verify(studentRepository).findAll(); // Vérifie que le repo a été appelé
    }

    // --- TEST 2 : Trouver par Email (Succès + Conversion DTO) ---
    @Test
    void shouldFindStudentByEmailAndConvertToDTO() {
        // ARRANGE
        String email = "test@enicarthage.tn";
        Etudiant etudiant = new Etudiant();
        etudiant.setId(1L);
        etudiant.setEmail(email);
        etudiant.setNom("Ben Ali");

        // Simulation : Si le repo cherche cet email, il trouve cet étudiant
        when(studentRepository.findByEmail(email)).thenReturn(Optional.of(etudiant));

        // ACT
        EtudiantDTO result = studentService.findByEmail(email);

        // ASSERT
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("Ben Ali", result.getNom()); // Vérifie aussi que la méthode privée toDTO a fonctionné
    }

    // --- TEST 3 : Trouver par Email (Non trouvé) ---
    @Test
    void shouldReturnNullIfEmailNotFound() {
        // ARRANGE
        String email = "inconnu@enicarthage.tn";
        when(studentRepository.findByEmail(email)).thenReturn(Optional.empty());

        // ACT
        EtudiantDTO result = studentService.findByEmail(email);

        // ASSERT
        assertNull(result);
    }

    // --- TEST 4 : Mise à jour (Update logic) ---
    @Test
    void shouldUpdateStudentDetailsSuccessfully() {
        // ARRANGE
        Long id = 1L;
        Etudiant existingStudent = new Etudiant();
        existingStudent.setId(id);

        // Nouvelles valeurs - fix enum instantiation
        Classe newClasse = Classe.TROISIEME; // Example enum value
        Specialite newSpec = Specialite.INFO; // Example enum value
        Groupe newGroupe = Groupe.A; // Example enum value

        when(studentRepository.findById(id)).thenReturn(Optional.of(existingStudent));
        // Important : Quand on save, on retourne l'objet modifié
        when(studentRepository.save(any(Etudiant.class))).thenAnswer(i -> i.getArguments()[0]);

        // ACT
        Etudiant updated = studentService.updateStudentDetails(id, newClasse, newSpec, newGroupe);

        // ASSERT
        assertNotNull(updated);
        assertEquals(newClasse, updated.getClasse());
        assertEquals(newGroupe, updated.getGroupe());

        // Vérification CRITIQUE : on s'assure que la méthode save() a bien été appelée
        verify(studentRepository).save(existingStudent);
    }
}