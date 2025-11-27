package tn.enicarthage.absencemanagement.etudiants.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;

import org.junit.jupiter.api.Test;

class JourEnumTest {

    @Test
    void toDayOfWeek_returns_expected_mappings() {
        assertEquals(DayOfWeek.MONDAY, jour.LUNDI.toDayOfWeek());
        assertEquals(DayOfWeek.TUESDAY, jour.MARDI.toDayOfWeek());
        assertEquals(DayOfWeek.WEDNESDAY, jour.MERCREDI.toDayOfWeek());
        assertEquals(DayOfWeek.THURSDAY, jour.JEUDI.toDayOfWeek());
        assertEquals(DayOfWeek.FRIDAY, jour.VENDREDI.toDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, jour.SAMEDI.toDayOfWeek());
    }
}

