package tn.enicarthage.absencemanagement.administration.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdminTest {
    @Test
    void testConstructorAndGettersSetters() {
        Admin admin = new Admin();
        admin.setNumtel("99887766");
        assertEquals("99887766", admin.getNumtel());
    }

    @Test
    void testToStringNotNull() {
        Admin admin = new Admin();
        assertNotNull(admin.toString());
    }
}

