package hospital.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Scenarios 2 and 3: urgency ordering")
class PatientUrgencyComparatorTest {
    private final PatientUrgencyComparator order = new PatientUrgencyComparator();

    private static Patient patient(int id, int level, int arrival) {
        return new Patient(id, "Test Patient", UrgencyLevel.fromLevel(level), arrival);
    }

    @Test
    @DisplayName("S3 A more urgent patient comes first even after arriving later")
    void urgencyFirst() {
        assertTrue(order.compare(patient(2, 1, 500), patient(1, 2, 0)) < 0);
        assertTrue(order.compare(patient(1, 5, 0), patient(2, 4, 500)) > 0);
    }

    @Test
    @DisplayName("S2 With equal urgency the earlier arrival comes first")
    void arrivalBreaksTies() {
        assertTrue(order.compare(patient(9, 3, 10), patient(1, 3, 11)) < 0);
    }

    @Test
    @DisplayName("S2 With equal urgency and arrival the lower ID comes first")
    void idBreaksRemainingTies() {
        assertTrue(order.compare(patient(1, 3, 10), patient(2, 3, 10)) < 0);
        assertEquals(0, order.compare(patient(1, 3, 10), patient(1, 3, 10)));
    }
}
