package tn.enicarthage.absencemanagement.administration.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import tn.enicarthage.absencemanagement.administration.service.StudentService;
import tn.enicarthage.absencemanagement.etudiants.model.Classe;
import tn.enicarthage.absencemanagement.etudiants.model.Etudiant;
import tn.enicarthage.absencemanagement.etudiants.model.Groupe;
import tn.enicarthage.absencemanagement.etudiants.model.Specialite;

@WebMvcTest(controllers = StudentController.class)
@AutoConfigureMockMvc(addFilters = false) // Désactive la sécurité pour se concentrer sur le contrôleur
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    // TC-INT-API-01 : Vérification endpoint récupération de tous les étudiants
    @Test
    void testGetAllStudents_ShouldReturnList() throws Exception {
        // Given (Fixtures Tunisiennes)
        Etudiant e1 = new Etudiant();
        e1.setId(1L);
        e1.setNom("Ben Salah");
        e1.setPrenom("Chaima");
        e1.setEmail("chaima.bensalah@example.tn");
        e1.setClasse(Classe.TROISIEME);
        e1.setSpecialite(Specialite.INFO);
        e1.setGroupe(Groupe.A);

        Etudiant e2 = new Etudiant();
        e2.setId(2L);
        e2.setNom("Tounsi");
        e2.setPrenom("Youssef");
        e2.setEmail("youssef.tounsi@example.tn");
        e2.setClasse(Classe.PREMIERE);
        e2.setSpecialite(Specialite.INFO);
        e2.setGroupe(Groupe.B);

        given(studentService.getAllStudents()).willReturn(List.of(e1, e2));

        // When & Then
        mockMvc.perform(get("/api/admin/students")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Ben Salah"))
                .andExpect(jsonPath("$[1].prenom").value("Youssef"));
    }

    // TC-INT-API-02 : Vérification endpoint détails étudiant par ID
    @Test
    void testGetStudentDetailsById_Success() throws Exception {
        // Given
        Long id = 1L;
        Etudiant e1 = new Etudiant();
        e1.setId(id);
        e1.setClasse(Classe.TROISIEME);
        e1.setSpecialite(Specialite.INFO);
        e1.setGroupe(Groupe.A);

        given(studentService.getStudentById(id)).willReturn(e1);

        // When & Then
        mockMvc.perform(get("/api/etudiantt/{id}/details", id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classe").value("TROISIEME"))
                .andExpect(jsonPath("$.specialite").value("INFO"))
                .andExpect(jsonPath("$.groupe").value("A"));
    }

    // TC-INT-API-03 : Vérification endpoint détails étudiant - Not Found
    @Test
    void testGetStudentDetailsById_NotFound() throws Exception {
        // Given
        Long id = 99L;
        given(studentService.getStudentById(id)).willReturn(null);

        // When & Then
        mockMvc.perform(get("/api/etudiantt/{id}/details", id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // TC-INT-API-04 : Mise à jour détails étudiant - Succès
    @Test
    void testUpdateStudentDetails_Success() throws Exception {
        // Given
        Long id = 1L;
        Map<String, String> updates = new HashMap<>();
        updates.put("classe", "DEUXIEME");
        updates.put("specialite", "INFO");
        updates.put("groupe", "A");

        Etudiant updatedEtudiant = new Etudiant();
        updatedEtudiant.setId(id);
        updatedEtudiant.setClasse(Classe.DEUXIEME);
        updatedEtudiant.setSpecialite(Specialite.INFO);
        updatedEtudiant.setGroupe(Groupe.A);

        given(studentService.updateStudentDetails(eq(id), eq(Classe.DEUXIEME), eq(Specialite.INFO), eq(Groupe.A)))
                .willReturn(updatedEtudiant);

        // When & Then
        mockMvc.perform(put("/api/etudiant/{id}/details", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classe").value("DEUXIEME"));
    }

    // TC-INT-API-05 : Mise à jour détails étudiant - Validation Error (Bad Request)
    @Test
    void testUpdateStudentDetails_BadRequest_InvalidEnum() throws Exception {
        // Given
        Long id = 1L;
        Map<String, String> updates = new HashMap<>();
        updates.put("classe", "INVALID_CLASSE"); // Valeur invalide

        // When & Then
        mockMvc.perform(put("/api/etudiant/{id}/details", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
