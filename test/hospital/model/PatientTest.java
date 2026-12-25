package hospital.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Scenarios 1 and 6: patient data")
class PatientTest {
    private static void assertRejected(int id, String name, UrgencyLevel urgency, int arrival) {
        assertThrows(InvalidPatientException.class, () -> new Patient(id, name, urgency, arrival));
    }

    @Test
    @DisplayName("S1 A valid patient keeps its data and starts as waiting")
    void validPatient() {
        Patient p = new Patient(7, "  Ayse Yilmaz ", UrgencyLevel.URGENT, 12);
        assertEquals(7, p.getId());
        assertEquals("Ayse Yilmaz", p.getName());
        assertEquals(UrgencyLevel.URGENT, p.getUrgency());
        assertEquals(12, p.getArrivalTime());
        assertEquals(TreatmentStatus.WAITING, p.getStatus());
        assertEquals(0, p.getWaitingTime());
    }

    @Test
    @DisplayName("S1 Names with accents, apostrophes and hyphens are accepted")
    void internationalNames() {
        assertEquals("\u015eevval \u00c7elik", new Patient(1, "\u015eevval \u00c7elik", UrgencyLevel.URGENT, 0).getName());
        assertEquals("Mary-Ann O'Neil", new Patient(1, "Mary-Ann O'Neil", UrgencyLevel.URGENT, 0).getName());
    }

    @Test
    @DisplayName("S6 Invalid ID, name, urgency or arrival time is rejected")
    void invalidData() {
        assertRejected(0, "Ali Kaya", UrgencyLevel.URGENT, 0);
        assertRejected(-5, "Ali Kaya", UrgencyLevel.URGENT, 0);
        assertRejected(1, null, UrgencyLevel.URGENT, 0);
        assertRejected(1, "   ", UrgencyLevel.URGENT, 0);
        assertRejected(1, "Ali123", UrgencyLevel.URGENT, 0);
        assertRejected(1, "Kaya, Ali", UrgencyLevel.URGENT, 0);
        assertRejected(1, "A".repeat(Patient.MAX_NAME_LENGTH + 1), UrgencyLevel.URGENT, 0);
        assertRejected(1, "Ali Kaya", null, 0);
        assertRejected(1, "Ali Kaya", UrgencyLevel.URGENT, -1);
        assertRejected(1, "Ali Kaya", UrgencyLevel.URGENT, Patient.MAX_ARRIVAL_TIME + 1);
    }

    @Test
    @DisplayName("S6 Urgency numbers outside 1-5 are rejected")
    void invalidUrgencyNumbers() {
        assertEquals(UrgencyLevel.CRITICAL, UrgencyLevel.fromLevel(1));
        assertEquals(UrgencyLevel.NON_URGENT, UrgencyLevel.fromLevel(5));
        assertThrows(InvalidPatientException.class, () -> UrgencyLevel.fromLevel(0));
        assertThrows(InvalidPatientException.class, () -> UrgencyLevel.fromLevel(6));
    }
}
