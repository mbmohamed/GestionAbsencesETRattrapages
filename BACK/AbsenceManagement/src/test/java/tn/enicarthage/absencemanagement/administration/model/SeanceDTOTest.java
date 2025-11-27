package tn.enicarthage.absencemanagement.administration.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tn.enicarthage.absencemanagement.enseignants.model.Aceptee;

class SeanceDTOTest {
    @Test
    void testConstructorAndGettersSetters() {
        SeanceDTO dto = new SeanceDTO();
        dto.setId(10);
        dto.setMatiere("Math");
        dto.setIsRattrapage(Aceptee.oui);
        dto.setEnseignantNom("hamda");
        dto.setEnseignantPrenom("hatem");
        dto.setSalleNumero("25");
        dto.setRattrapageId(99L);

        assertEquals(10, dto.getId());
        assertEquals("Math", dto.getMatiere());
        assertEquals(Aceptee.oui, dto.getIsRattrapage());
        assertEquals("hamda", dto.getEnseignantNom());
        assertEquals("hatem", dto.getEnseignantPrenom());
        assertEquals("25", dto.getSalleNumero());
        assertEquals(99L, dto.getRattrapageId());
    }

    @Test
    void testToStringNotNull() {
        SeanceDTO dto = new SeanceDTO();
        assertNotNull(dto.toString());
    }
}

