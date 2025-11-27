package tn.enicarthage.absencemanagement.administration.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import jakarta.persistence.EntityExistsException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import tn.enicarthage.absencemanagement.UserRepository;
import tn.enicarthage.absencemanagement.administration.model.SignupRequest;
import tn.enicarthage.absencemanagement.administration.model.SignupRequest.UserType;
import tn.enicarthage.absencemanagement.etudiants.model.Etudiant;
import tn.enicarthage.absencemanagement.etudiants.model.User;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterUser_Etudiant_Success() {
        // Given
        SignupRequest request = new SignupRequest();
        request.setNom("Doe");
        request.setPrenom("John");
        request.setEmail("john.doe@example.com");
        request.setPassword("password123");
        request.setUserType(UserType.ETUDIANT);

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(Etudiant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = userService.registerUser(request);

        // Then
        assertNotNull(result);
        assertTrue(result instanceof Etudiant);
        assertEquals("john.doe@example.com", result.getEmail());
        assertEquals("encodedPassword", result.getMotdepass());
        verify(userRepository).save(any(Etudiant.class));
    }

    @Test
    void testRegisterUser_Enseignant_Success() {
        // Given
        SignupRequest request = new SignupRequest();
        request.setNom("Smith");
        request.setPrenom("Jane");
        request.setEmail("jane.smith@example.com");
        request.setPassword("securePass");
        request.setUserType(UserType.ENSEIGNANT);
        request.setGrade("Professeur");
        request.setNumTel("12345678");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPass");
        when(userRepository.save(any(Enseignant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = userService.registerUser(request);

        // Then
        assertNotNull(result);
        assertTrue(result instanceof Enseignant);
        Enseignant ens = (Enseignant) result;
        assertEquals("Professeur", ens.getGrade());
        assertEquals("12345678", ens.getNum_tel());
    }

    @Test
    void testRegisterUser_DuplicateEmail() {
        // Given
        SignupRequest request = new SignupRequest();
        request.setNom("Doe");
        request.setPrenom("John");
        request.setEmail("john.doe@example.com");
        request.setPassword("password");
        request.setUserType(UserType.ETUDIANT);

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(new Etudiant()));

        // When & Then
        assertThrows(EntityExistsException.class, () -> userService.registerUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRegisterUser_InvalidEmail() {
        // Given
        SignupRequest request = new SignupRequest();
        request.setEmail("invalid-email");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(request));
    }

    @Test
    void testRegisterUser_MissingFields() {
        // Given
        SignupRequest request = new SignupRequest();
        // Missing email, password, etc.

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(request));
    }
}
