package tn.enicarthage.absencemanagement.administration.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tn.enicarthage.absencemanagement.administration.service.EnseignantService;
import tn.enicarthage.absencemanagement.enseignants.model.Enseignant;

@WebMvcTest(controllers = EnseignantController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnseignantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EnseignantService enseignantService;

    // TC-INT-API-06 : Vérification endpoint récupération de tous les enseignants
    @Test
    void testGetAllEnseignants_ShouldReturnList() throws Exception {
        // Given (Fixtures Tunisiennes)
        Enseignant e1 = new Enseignant();
        e1.setId(1L);
        e1.setNom("Trabelsi");
        e1.setPrenom("Moncef");
        e1.setEmail("moncef.trabelsi@example.tn");
        e1.setGrade("Maitre Assistant");
        e1.setNum_tel("98123456");
        e1.setNbAbsences(0);

        Enseignant e2 = new Enseignant();
        e2.setId(2L);
        e2.setNom("Ben Ali");
        e2.setPrenom("Leila");
        e2.setEmail("leila.benali@example.tn");
        e2.setGrade("Professeur");
        e2.setNum_tel("50123456");
        e2.setNbAbsences(2);

        given(enseignantService.getAllEnseignants()).willReturn(List.of(e1, e2));

        // When & Then
        mockMvc.perform(get("/api/admin/enseignants")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Trabelsi"))
                .andExpect(jsonPath("$[1].prenom").value("Leila"));
    }
}
