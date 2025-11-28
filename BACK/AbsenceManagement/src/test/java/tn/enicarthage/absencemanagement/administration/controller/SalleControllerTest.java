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

import tn.enicarthage.absencemanagement.administration.service.SalleService;

@WebMvcTest(controllers = SalleController.class)
@AutoConfigureMockMvc(addFilters = false)
class SalleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SalleService salleService;

    // TC-INT-API-07 : Vérification endpoint récupération de toutes les salles
    @Test
    void testGetAllSalles_ShouldReturnList() throws Exception {
        // Given (Fixtures Tunisiennes)
        List<String> salles = List.of("Salle Ibn Khaldoun", "Amphi Carthage", "Labo Info 1");

        given(salleService.getALL()).willReturn(salles);

        // When & Then
        mockMvc.perform(get("/api/Salles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(3))
                .andExpect(jsonPath("$[0]").value("Salle Ibn Khaldoun"))
                .andExpect(jsonPath("$[1]").value("Amphi Carthage"));
    }
}
