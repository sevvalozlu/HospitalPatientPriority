package hospital.data;

import hospital.model.InvalidPatientException;
import hospital.model.Patient;
import hospital.model.UrgencyLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Registration, data generation and CSV files")
class PatientDataTest {
    @TempDir
    Path folder;

    private static String describe(List<Patient> patients) {
        return patients.toString();
    }

    @Test
    @DisplayName("S1 Registered patients are found by ID; unknown IDs give null")
    void registerAndFind() {
        PatientRegistry registry = new PatientRegistry();
        assertEquals(1, registry.nextId());
        Patient patient = new Patient(41, "Elif Demir", UrgencyLevel.STANDARD, 5);
        registry.add(patient);
        assertSame(patient, registry.find(41));
        assertNull(registry.find(42));
        assertEquals(42, registry.nextId());
    }

    @Test
    @DisplayName("S6 A duplicate ID is rejected and the first patient is kept")
    void duplicateId() {
        PatientRegistry registry = new PatientRegistry();
        Patient first = new Patient(1, "Elif Demir", UrgencyLevel.STANDARD, 5);
        registry.add(first);
        assertThrows(InvalidPatientException.class,
                () -> registry.add(new Patient(1, "Ali Kaya", UrgencyLevel.URGENT, 6)));
        assertSame(first, registry.find(1));
        assertEquals(1, registry.size());
    }

    @Test
    @DisplayName("S7 All 100,000 patients can be looked up")
    void largeRegistry() {
        PatientRegistry registry = new PatientRegistry();
        List<Patient> patients = new PatientDataGenerator(1).generate(100_000, 1);
        patients.forEach(registry::add);
        for (Patient p : patients) {
            assertSame(p, registry.find(p.getId()));
        }
        assertEquals(patients, registry.all());
    }

    @Test
    @DisplayName("The generator is reproducible and covers every urgency level")
    void generator() {
        List<Patient> patients = new PatientDataGenerator(5).generate(120, 1);
        assertEquals(describe(patients), describe(new PatientDataGenerator(5).generate(120, 1)));
        assertEquals(120, patients.size());
        Set<UrgencyLevel> levels = EnumSet.noneOf(UrgencyLevel.class);
        for (int i = 0; i < patients.size(); i++) {
            levels.add(patients.get(i).getUrgency());
            assertTrue(i == 0 || patients.get(i).getArrivalTime() >= patients.get(i - 1).getArrivalTime());
        }
        assertEquals(EnumSet.allOf(UrgencyLevel.class), levels);
        assertThrows(IllegalArgumentException.class, () -> new PatientDataGenerator(1).generate(0, 1));
    }

    @Test
    @DisplayName("Saving and loading a CSV file gives the same patients")
    void csvRoundTrip() throws IOException {
        List<Patient> patients = new PatientDataGenerator(5).generate(150, 1);
        Path file = folder.resolve("sub/patients.csv");
        PatientCsvFile.save(file, patients);
        assertEquals(describe(patients), describe(PatientCsvFile.load(file)));
    }

    @Test
    @DisplayName("The supplied dataset equals the generator's default output")
    void suppliedDataset() throws IOException {
        List<Patient> expected = new PatientDataGenerator(PatientDataGenerator.DEFAULT_SEED)
                .generate(PatientDataGenerator.DEFAULT_COUNT, 1);
        assertEquals(describe(expected), describe(PatientCsvFile.load(Paths.get("data/patients.csv"))));
    }

    @Test
    @DisplayName("S6 Bad CSV rows are rejected with their line number")
    void invalidCsv() throws IOException {
        String[] badRows = {"2,Ali Kaya,6,10", "2,Ali Kaya,x,10", "2,Ali Kaya,3", "2,,3,10", "2,Ali Kaya,3,-1", "1,Ali Kaya,3,4"};
        for (String badRow : badRows) {
            Path file = folder.resolve("bad.csv");
            Files.write(file, List.of(PatientCsvFile.HEADER, "1,Elif Demir,2,0", badRow));
            InvalidPatientException e = assertThrows(InvalidPatientException.class, () -> PatientCsvFile.load(file));
            assertTrue(e.getMessage().startsWith("Line 3:"), e.getMessage());
        }
    }
}
