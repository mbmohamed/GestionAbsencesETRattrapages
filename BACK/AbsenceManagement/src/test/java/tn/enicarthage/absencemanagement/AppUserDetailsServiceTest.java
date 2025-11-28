package tn.enicarthage.absencemanagement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import tn.enicarthage.absencemanagement.administration.model.Admin;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;
import tn.enicarthage.absencemanagement.etudiants.model.Etudiant;
import tn.enicarthage.absencemanagement.etudiants.model.User;

@ExtendWith(MockitoExtension.class)
class AppUserDetailsServiceTest {

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private AppUserDetailsService service;

    @Test
    void testLoadUserByUsername_Admin_Success() {
        // Given
        String email = "admin@test.com";
        Admin admin = new Admin();
        admin.setId(1L);
        admin.setEmail(email);
        admin.setMotdepass("pass");
        admin.setNom("Admin");
        admin.setPrenom("Super");

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(admin));

        // When
        UserDetails result = service.loadUserByUsername(email);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testLoadUserByUsername_Etudiant_Success() {
        // Given
        String email = "student@test.com";
        Etudiant etudiant = new Etudiant();
        etudiant.setId(2L);
        etudiant.setEmail(email);
        etudiant.setMotdepass("pass");
        etudiant.setNom("Student");
        etudiant.setPrenom("John");

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(etudiant));

        // When
        UserDetails result = service.loadUserByUsername(email);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ETUDIANT")));
    }

    @Test
    void testLoadUserByUsername_Enseignant_Success() {
        // Given
        String email = "teacher@test.com";
        Enseignant enseignant = new Enseignant();
        enseignant.setId(3L);
        enseignant.setEmail(email);
        enseignant.setMotdepass("pass");
        enseignant.setNom("Teacher");
        enseignant.setPrenom("Jane");

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(enseignant));

        // When
        UserDetails result = service.loadUserByUsername(email);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ENSEIGNANT")));
    }

    @Test
    void testLoadUserByUsername_UnknownType_Success() {
        // Given
        String email = "user@test.com";
        User user = new TestUser(); // Use concrete subclass
        user.setId(4L);
        user.setEmail(email);
        user.setMotdepass("pass");
        user.setNom("User");
        user.setPrenom("Basic");

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(user));

        // When
        UserDetails result = service.loadUserByUsername(email);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    // Concrete subclass for testing
    static class TestUser extends User {
        private static final long serialVersionUID = 1L;
    }

    @Test
    void testLoadUserByUsername_NotFound() {
        // Given
        String email = "notfound@test.com";
        when(userRepo.findByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername(email));
    }
}
