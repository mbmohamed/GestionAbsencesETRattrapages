package tn.enicarthage.absencemanagement.enseignants.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NumSeanceEnumTest {
    @Test
    void testEnumValues() {
        numSeance[] values = numSeance.values();
        assertEquals(5, values.length);
        assertEquals(numSeance.S1, numSeance.valueOf("S1"));
        assertEquals(numSeance.S5, numSeance.valueOf("S5"));
    }
}

