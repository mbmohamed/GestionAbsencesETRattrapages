package tn.enicarthage.absencemanagement.administration.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import tn.enicarthage.absencemanagement.enseignants.model.Rattrappage;
import tn.enicarthage.absencemanagement.etudiants.model.Seance;

class SalleTest {
    @Test
    void testConstructorAndGettersSetters() {
        Salle salle = new Salle();
        salle.setNoSalle("SL12");
        List<Rattrappage> rattrapages = new ArrayList<>();
        List<Seance> seances = new ArrayList<>();
        List<Seance> evenements = new ArrayList<>();
        salle.setListeRattrapages(rattrapages);
        salle.setListeSeances(seances);
        salle.setListeEvenements(evenements);

        assertEquals("SL12", salle.getNoSalle());
        assertEquals(rattrapages, salle.getListeRattrapages());
        assertEquals(seances, salle.getListeSeances());
        assertEquals(evenements, salle.getListeEvenements());
    }

    @Test
    void testToStringNotNull() {
        Salle salle = new Salle();
        assertNotNull(salle.toString());
    }
}

