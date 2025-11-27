package tn.enicarthage.absencemanagement.administration.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Date;
import tn.enicarthage.absencemanagement.enseignants.model.Aceptee;
import tn.enicarthage.absencemanagement.enseignants.model.numSeance;

class AbsenceDTOTest {
    @Test
    void testConstructorAndGettersSetters() {
        AbsenceDTO dto = new AbsenceDTO();
        dto.setId(1L);
        dto.setDate_db(Date.valueOf("2025-10-20"));
        dto.setDate_fin(Date.valueOf("2025-10-21"));
        dto.setSeancedb(numSeance.S1);
        dto.setSeancefin(numSeance.S2);
        dto.setAcceptee(Aceptee.oui);
        dto.setIdens(42L);
        dto.setNom("TestNom");
        dto.setPrenom("TestPrenom");
        dto.setGrade("Prof");
        dto.setNum_tel("12345678");
        dto.setNbAbsences(3);

        assertEquals(1L, dto.getId());
        assertEquals(Date.valueOf("2025-10-20"), dto.getDate_db());
        assertEquals(Date.valueOf("2025-10-21"), dto.getDate_fin());
        assertEquals(numSeance.S1, dto.getSeancedb());
        assertEquals(numSeance.S2, dto.getSeancefin());
        assertEquals(Aceptee.oui, dto.getAcceptee());
        assertEquals(42L, dto.getIdens());
        assertEquals("TestNom", dto.getNom());
        assertEquals("TestPrenom", dto.getPrenom());
        assertEquals("Prof", dto.getGrade());
        assertEquals("12345678", dto.getNum_tel());
        assertEquals(3, dto.getNbAbsences());
    }

    @Test
    void testToStringNotNull() {
        AbsenceDTO dto = new AbsenceDTO();
        assertNotNull(dto.toString());
    }
}

