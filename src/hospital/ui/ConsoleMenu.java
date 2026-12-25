package hospital.ui;

import hospital.benchmark.PerformanceBenchmark;
import hospital.data.PatientCsvFile;
import hospital.data.PatientDataGenerator;
import hospital.model.InvalidPatientException;
import hospital.model.Patient;
import hospital.model.PatientUrgencyComparator;
import hospital.model.TreatmentStatus;
import hospital.model.UrgencyLevel;
import hospital.report.ReportPrinter;
import hospital.simulation.HospitalSimulator;
import hospital.simulation.HospitalSystem;
import hospital.simulation.PatientRecord;
import hospital.simulation.SimulationResult;
import hospital.simulation.Strategy;
import hospital.simulation.StrategyComparison;
import hospital.structures.MergeSort;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/** The main menu. It reads the user's choices and delegates the work to the other classes. */
public class ConsoleMenu {
    private static final int LAST_OPTION = 22;
    private static final int LONGEST_WAITS_SHOWN = 5;
    private static final String DEFAULT_FILE = "data/patients.csv";

    private final HospitalSystem hospital = new HospitalSystem();
    private final InputReader input;
    private final PrintStream out;
    private final ReportPrinter report;

    public ConsoleMenu(InputStream in, PrintStream out) {
        this.input = new InputReader(in, out);
        this.out = out;
        this.report = new ReportPrinter(out);
    }

    /** Shows the menu until the user exits or the input ends. */
    public void run() {
        report.title("HOSPITAL PATIENT PRIORITY MANAGEMENT SYSTEM");
        try {
            while (true) {
                printMenu();
                int choice = input.readInt("Choose an option: ", 0, LAST_OPTION);
                if (choice == 0) {
                    out.println("Goodbye.");
                    return;
                }
                try {
                    execute(choice);
                } catch (InvalidPatientException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            out.println();
            out.println("Input ended. Goodbye.");
        }
    }

    private void printMenu() {
        report.title("MAIN MENU (registered patients: " + hospital.getRegistry().size() + ")");
        out.println("PATIENTS");
        out.println("  1. Register a new patient");
        out.println("  2. Generate simulated patients");
        out.println("  3. Assign an urgency level");
        out.println("  4. Display all patients");
        out.println("  5. Display patients by medical urgency");
        out.println("PROCESSING");
        out.println("  6. Process patients with the Priority Queue");
        out.println("  7. Process patients with the FIFO Queue");
        out.println("  8. Display the waiting list");
        out.println(" 22. Treat the next patient (one at a time, by priority)");
        out.println("LOOKUP");
        out.println("  9. Display patient information");
        out.println(" 10. Search for a patient by ID");
        out.println(" 11. Track treatment status");
        out.println(" 12. Calculate individual waiting times");
        out.println("REPORTS");
        out.println(" 13. Report: treated patients");
        out.println(" 14. Report: patients still waiting");
        out.println(" 15. Average waiting time");
        out.println(" 16. Maximum waiting time");
        out.println(" 17. Compare Priority Queue and FIFO Queue");
        out.println(" 18. Statistics for each urgency level");
        out.println("DATA AND PERFORMANCE");
        out.println(" 19. Save patients to a CSV file");
        out.println(" 20. Load patients from a CSV file");
        out.println(" 21. Measure performance");
        out.println("  0. Exit");
    }

    private void execute(int choice) {
        switch (choice) {
            case 1: registerPatient(); break;
            case 2: generatePatients(); break;
            case 3: assignUrgency(); break;
            case 4: displayAll(); break;
            case 5: displayByUrgency(); break;
            case 6: process(Strategy.PRIORITY); break;
            case 7: process(Strategy.FIFO); break;
            case 8: displayWaitingList(); break;
            case 9: displayPatient(); break;
            case 10: searchPatient(); break;
            case 11: trackStatus(); break;
            case 12: individualWaitingTimes(); break;
            case 13: treatedReport(); break;
            case 14: waitingReport(); break;
            case 15: averageWaitingTime(); break;
            case 16: maximumWaitingTime(); break;
            case 17: compareStrategies(); break;
            case 18: urgencyStatistics(); break;
            case 19: savePatients(); break;
            case 20: loadPatients(); break;
            case 21: measurePerformance(); break;
            case 22: treatNextPatient(); break;
            default: throw new IllegalStateException("Unhandled menu option " + choice);
        }
    }

    // ---- Patients ----

    private void registerPatient() {
        report.title("REGISTER A NEW PATIENT");
        String idText = input.readLine("Patient ID (Enter = automatic): ");
        int id;
        if (idText.isEmpty()) {
            id = hospital.getRegistry().nextId();
        } else {
            try {
                id = Integer.parseInt(idText);
            } catch (NumberFormatException e) {
                throw new InvalidPatientException("Patient ID must be a whole number.");
            }
        }
        // Checked here as well, so that the user does not fill in the whole form for nothing.
        if (hospital.getRegistry().find(id) != null) {
            throw new InvalidPatientException("Patient ID " + id + " is already registered.");
        }
        String name = Patient.validateName(input.readLine("Name: "));
        UrgencyLevel urgency = readUrgency();
        int arrival = input.readInt("Arrival time in minutes: ", 0, Patient.MAX_ARRIVAL_TIME);
        Patient patient = hospital.register(id, name, urgency, arrival);
        out.println("Registered: " + patient);
    }

    private void generatePatients() {
        report.title("GENERATE SIMULATED PATIENTS");
        out.println("This replaces the patients that are registered now.");
        int count = input.readInt("Number of patients (Enter = " + PatientDataGenerator.DEFAULT_COUNT + "): ",
                1, PatientDataGenerator.MAX_COUNT, PatientDataGenerator.DEFAULT_COUNT);
        int seed = input.readInt("Random seed (Enter = " + PatientDataGenerator.DEFAULT_SEED + "): ",
                0, Integer.MAX_VALUE, (int) PatientDataGenerator.DEFAULT_SEED);
        hospital.replaceAll(new PatientDataGenerator(seed).generate(count, 1));
        out.println("Generated " + count + " patients with seed " + seed + ".");
    }

    private void assignUrgency() {
        report.title("ASSIGN AN URGENCY LEVEL");
        Patient patient = readPatient();
        if (patient == null) {
            return;
        }
        out.println("Current level: " + patient.getUrgency());
        hospital.assignUrgency(patient.getId(), readUrgency());
        out.println("Updated: " + patient);
        out.println("Earlier processing results were cleared because the data changed.");
    }

    private void displayAll() {
        report.title("ALL REGISTERED PATIENTS");
        report.patients(hospital.getRegistry().all());
    }

    private void displayByUrgency() {
        report.title("PATIENTS BY MEDICAL URGENCY");
        report.patients(MergeSort.sorted(hospital.getRegistry().all(), new PatientUrgencyComparator()));
    }

    // ---- Processing ----

    private void process(Strategy strategy) {
        report.title("PROCESS PATIENTS: " + strategy);
        if (!hasPatients()) {
            return;
        }
        int doctors = readDoctors();
        int stopTime = input.readInt("Stop at minute (Enter = treat everyone): ",
                0, Patient.MAX_ARRIVAL_TIME, HospitalSimulator.RUN_TO_END);
        SimulationResult result = hospital.process(strategy, doctors, stopTime);
        out.println();
        report.summary(result);
    }

    /** Treats one patient per call. Patients registered in between join the same run. */
    private void treatNextPatient() {
        report.title("TREAT THE NEXT PATIENT");
        if (!hasPatients()) {
            return;
        }
        if (!hospital.isStepByStep()) {
            out.println("Starting at minute 0. Earlier processing results are cleared.");
            hospital.startStepByStep(readDoctors());
        }
        Patient patient = hospital.treatNext();
        int minute = hospital.getLastResult().getEndTime();
        if (patient == null) {
            out.println("Nobody is left to treat. All treatments were completed by minute " + minute + ".");
            return;
        }
        out.println("Minute " + minute + ": treatment starts for patient #" + patient.getId() + " " + patient.getName()
                + " [" + patient.getUrgency() + "]");
        out.println("Arrived at minute " + patient.getArrivalTime() + ", waited " + patient.getWaitingTime()
                + " minutes, treatment takes " + patient.getUrgency().getTreatmentMinutes() + " minutes.");
        out.println("Now waiting: " + withStatus(TreatmentStatus.WAITING).size()
                + ", not arrived yet: " + withStatus(TreatmentStatus.NOT_ARRIVED).size());
    }

    private void displayWaitingList() {
        report.title("WAITING LIST (in order of medical priority)");
        report.patients(MergeSort.sorted(withStatus(TreatmentStatus.WAITING), new PatientUrgencyComparator()));
    }

    // ---- Lookup ----

    private void displayPatient() {
        report.title("PATIENT INFORMATION");
        Patient patient = readPatient();
        if (patient != null) {
            report.patientDetails(patient);
        }
    }

    private void searchPatient() {
        report.title("SEARCH BY ID");
        Patient patient = readPatient();
        if (patient != null) {
            out.println("Found: " + patient);
        }
    }

    private void trackStatus() {
        report.title("TREATMENT STATUS");
        for (TreatmentStatus status : TreatmentStatus.values()) {
            out.println(status + ": " + withStatus(status).size());
        }
        String idText = input.readLine("Patient ID for one patient's status (Enter = back): ");
        if (idText.isEmpty()) {
            return;
        }
        try {
            Patient patient = hospital.getRegistry().find(Integer.parseInt(idText));
            out.println(patient == null ? "No patient has ID " + idText + "."
                    : patient.getName() + " is: " + patient.getStatus());
        } catch (NumberFormatException e) {
            out.println("Error: Patient ID must be a whole number.");
        }
    }

    private void individualWaitingTimes() {
        report.title("INDIVIDUAL WAITING TIMES");
        SimulationResult result = requireResult();
        if (result == null) {
            return;
        }
        out.println("Strategy: " + result.getStrategy() + ". Waiting time = treatment start - arrival.");
        out.println("For patients who have not started, it is the wait up to minute " + result.getEndTime() + ".");
        List<PatientRecord> arrived = new ArrayList<>();
        for (PatientRecord record : result.getRecords()) {
            if (record.getStatus() != TreatmentStatus.NOT_ARRIVED) {
                arrived.add(record);
            }
        }
        report.records(arrived);
    }

    // ---- Reports ----

    private void treatedReport() {
        report.title("REPORT: TREATED PATIENTS");
        SimulationResult result = requireResult();
        if (result == null) {
            return;
        }
        out.println("  1 - In order of treatment");
        out.println("  2 - By waiting time, longest first");
        boolean byWait = input.readInt("Sort the report (Enter = 1): ", 1, 2, 1) == 2;
        out.println("Strategy: " + result.getStrategy() + (byWait ? ", longest wait first" : ", in order of treatment"));
        report.records(byWait ? result.treatedByWaitingTime() : result.withStatus(TreatmentStatus.TREATED));
    }

    private void waitingReport() {
        report.title("REPORT: PATIENTS STILL WAITING");
        SimulationResult result = requireResult();
        if (result != null) {
            out.println("Strategy: " + result.getStrategy() + ", at minute " + result.getEndTime());
            report.records(result.withStatus(TreatmentStatus.WAITING));
        }
    }

    private void averageWaitingTime() {
        report.title("AVERAGE WAITING TIME");
        SimulationResult result = requireResult();
        if (result != null) {
            out.println(String.format(Locale.ROOT, "%s: %.2f minutes over %d patients",
                    result.getStrategy(), result.getOverall().getAverage(), result.getOverall().getCount()));
        }
    }

    private void maximumWaitingTime() {
        report.title("MAXIMUM WAITING TIME");
        SimulationResult result = requireResult();
        if (result != null) {
            out.println(result.getStrategy() + ": " + result.getOverall().getMaximum() + " minutes");
            out.println("Longest waits:");
            report.records(result.longestWaits(LONGEST_WAITS_SHOWN));
        }
    }

    private void compareStrategies() {
        report.title("PRIORITY QUEUE AND FIFO QUEUE COMPARED");
        if (!hasPatients()) {
            return;
        }
        StrategyComparison comparison = hospital.compare(readDoctors());
        out.println();
        report.comparison(comparison);
        report.title("CRITICAL PATIENTS");
        report.criticalPatients(comparison);
    }

    private void urgencyStatistics() {
        report.title("STATISTICS FOR EACH URGENCY LEVEL");
        SimulationResult result = requireResult();
        if (result != null) {
            out.println("Strategy: " + result.getStrategy());
            report.urgencyStatistics(result);
        }
    }

    // ---- Data and performance ----

    private void savePatients() {
        report.title("SAVE PATIENTS");
        if (!hasPatients()) {
            return;
        }
        try {
            // Not data/patients.csv by default, so that the supplied dataset is not overwritten by accident.
            Path file = readPath("data/my-patients.csv");
            PatientCsvFile.save(file, hospital.getRegistry().all());
            out.println("Saved " + hospital.getRegistry().size() + " patients to " + file + ".");
        } catch (IOException | InvalidPathException e) {
            out.println("Error: The file could not be written (" + e + ").");
        }
    }

    private void loadPatients() {
        report.title("LOAD PATIENTS");
        out.println("This replaces the patients that are registered now.");
        try {
            Path file = readPath(DEFAULT_FILE);
            List<Patient> patients = PatientCsvFile.load(file);
            hospital.replaceAll(patients);
            out.println("Loaded " + patients.size() + " patients from " + file + ".");
        } catch (IOException | InvalidPathException e) {
            out.println("Error: The file could not be read (" + e + ").");
        }
    }

    private void measurePerformance() {
        report.title("PERFORMANCE");
        out.println("Measuring. This takes a few seconds...");
        new PerformanceBenchmark().run(out);
    }

    // ---- Helpers ----

    private Path readPath(String defaultFile) {
        String text = input.readLine("File (Enter = " + defaultFile + "): ");
        return Paths.get(text.isEmpty() ? defaultFile : text);
    }

    private int readDoctors() {
        return input.readInt("Number of doctors (Enter = " + HospitalSimulator.DEFAULT_DOCTORS + "): ",
                1, HospitalSimulator.MAX_DOCTORS, HospitalSimulator.DEFAULT_DOCTORS);
    }

    private UrgencyLevel readUrgency() {
        for (UrgencyLevel level : UrgencyLevel.values()) {
            out.println("  " + level);
        }
        return UrgencyLevel.fromLevel(input.readInt("Urgency level (1-5): ", 1, 5));
    }

    /** Asks for an ID and returns the patient, or prints a message and returns null. */
    private Patient readPatient() {
        if (!hasPatients()) {
            return null;
        }
        int id = input.readInt("Patient ID: ", 1, Integer.MAX_VALUE);
        Patient patient = hospital.getRegistry().find(id);
        if (patient == null) {
            out.println("No patient has ID " + id + ".");
        }
        return patient;
    }

    private boolean hasPatients() {
        if (hospital.getRegistry().isEmpty()) {
            out.println("No patients are registered. Use option 1, 2 or 20 first.");
            return false;
        }
        return true;
    }

    private SimulationResult requireResult() {
        if (hospital.getLastResult() == null) {
            out.println("No results yet. Process the patients with option 6 or 7 first.");
        }
        return hospital.getLastResult();
    }

    private List<Patient> withStatus(TreatmentStatus status) {
        List<Patient> matches = new ArrayList<>();
        for (Patient patient : hospital.getRegistry().all()) {
            if (patient.getStatus() == status) {
                matches.add(patient);
            }
        }
        return matches;
    }
}
