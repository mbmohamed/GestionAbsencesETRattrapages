package tn.enicarthage.absencemanagement.administration.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tn.enicarthage.absencemanagement.etudiants.model.Classe;
import tn.enicarthage.absencemanagement.etudiants.model.Specialite;
import tn.enicarthage.absencemanagement.etudiants.model.Groupe;

class EtudiantDTOTest {
    @Test
    void testConstructorAndGettersSetters() {
        EtudiantDTO dto = new EtudiantDTO();
        dto.setId(7L);
        dto.setNom("Ala");
        dto.setPrenom("Madani");
        dto.setEmail("ala@Maddeni.com");
        dto.setMotdepass("pass123");
        dto.setClasse(Classe.PREMIERE);
        dto.setSpecialite(Specialite.INFO);
        dto.setGroupe(Groupe.A);

        assertEquals(7L, dto.getId());
        assertEquals("Ala", dto.getNom());
        assertEquals("Madani", dto.getPrenom());
        assertEquals("ala@Maddeni.com", dto.getEmail());
        assertEquals("pass123", dto.getMotdepass());
        assertEquals(Classe.PREMIERE, dto.getClasse());
        assertEquals(Specialite.INFO, dto.getSpecialite());
        assertEquals(Groupe.A, dto.getGroupe());
    }

    @Test
    void testToStringNotNull() {
        EtudiantDTO dto = new EtudiantDTO();
        assertNotNull(dto.toString());
    }
}

