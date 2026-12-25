package hospital.simulation;

import hospital.model.Patient;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Runs both strategies on one dataset, to the end, with the same doctors and treatment times. */
public final class StrategyComparison {
    private final SimulationResult priority;
    private final SimulationResult fifo;

    public StrategyComparison(List<Patient> patients, int doctors) {
        HospitalSimulator simulator = new HospitalSimulator(doctors);
        this.priority = simulator.run(patients, Strategy.PRIORITY);
        this.fifo = simulator.run(patients, Strategy.FIFO);
        if (!describe(priority).equals(describe(fifo))) {
            throw new IllegalStateException("The strategies did not process the same patients.");
        }
    }

    /** The input data of every processed patient, regardless of treatment order. */
    private static Set<String> describe(SimulationResult result) {
        Set<String> patients = new HashSet<>();
        for (PatientRecord r : result.getRecords()) {
            patients.add(r.getPatientId() + "/" + r.getPatientName() + "/" + r.getUrgency() + "/" + r.getArrivalTime());
        }
        return patients;
    }

    public SimulationResult getPriority() {
        return priority;
    }

    public SimulationResult getFifo() {
        return fifo;
    }
}
