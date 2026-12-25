package hospital.data;

import hospital.model.InvalidPatientException;
import hospital.model.Patient;
import hospital.model.UrgencyLevel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reads and writes patient datasets as CSV. Names cannot contain commas, so no quoting is needed. */
public final class PatientCsvFile {
    static final String HEADER = "id,name,urgency,arrivalTime";

    private PatientCsvFile() {
    }

    public static void save(Path file, List<Patient> patients) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Patient p : patients) {
            lines.add(p.getId() + "," + p.getName() + "," + p.getUrgency().getLevel() + "," + p.getArrivalTime());
        }
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /** Loads every row or none: the first bad row stops the load and is named in the exception. */
    public static List<Patient> load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0).trim())) {
            throw new InvalidPatientException("The first line must be: " + HEADER);
        }
        List<Patient> patients = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) {
                continue;
            }
            Patient patient;
            try {
                patient = parse(lines.get(i));
            } catch (InvalidPatientException e) {
                throw new InvalidPatientException("Line " + (i + 1) + ": " + e.getMessage());
            }
            if (!seenIds.add(patient.getId())) {
                throw new InvalidPatientException("Line " + (i + 1) + ": duplicate ID " + patient.getId() + ".");
            }
            patients.add(patient);
        }
        return patients;
    }

    private static Patient parse(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 4) {
            throw new InvalidPatientException("expected 4 fields but found " + fields.length + ".");
        }
        try {
            return new Patient(Integer.parseInt(fields[0].trim()), fields[1],
                    UrgencyLevel.fromLevel(Integer.parseInt(fields[2].trim())),
                    Integer.parseInt(fields[3].trim()));
        } catch (NumberFormatException e) {
            throw new InvalidPatientException("ID, urgency and arrival time must be whole numbers.");
        }
    }
}
