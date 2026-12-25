package hospital.simulation;

import hospital.data.PatientRegistry;
import hospital.model.InvalidPatientException;
import hospital.model.Patient;
import hospital.model.UrgencyLevel;

import java.util.List;

/**
 * The application's state: the registered patients and the latest simulation run. Changing the
 * patients discards the latest run, so a report can never describe outdated data. The one
 * exception is a patient registered while patients are treated one at a time: they join that run.
 */
public class HospitalSystem {
    private final PatientRegistry registry = new PatientRegistry();
    private SimulationResult lastResult;
    /** The run that treatNext advances, or null if none is in progress. */
    private SimulationRun stepRun;

    public Patient register(int id, String name, UrgencyLevel urgency, int arrivalTime) {
        Patient patient = new Patient(id, name, urgency, arrivalTime);
        registry.add(patient);
        if (stepRun == null) {
            discardLastResult();
        } else {
            stepRun.addPatient(patient);
            applyResult(stepRun.currentResult());
        }
        return patient;
    }

    /** Replaces all patients with the given ones. */
    public void replaceAll(List<Patient> patients) {
        registry.clear();
        for (Patient patient : patients) {
            registry.add(patient);
        }
        discardLastResult();
    }

    public void assignUrgency(int patientId, UrgencyLevel urgency) {
        Patient patient = registry.find(patientId);
        if (patient == null) {
            throw new InvalidPatientException("No patient has ID " + patientId + ".");
        }
        patient.setUrgency(urgency);
        discardLastResult();
    }

    /** Runs one strategy and stores the outcome on the registered patients. */
    public SimulationResult process(Strategy strategy, int doctors, int stopTime) {
        stepRun = null;
        applyResult(new HospitalSimulator(doctors).run(registry.all(), strategy, stopTime));
        return lastResult;
    }

    /** Starts treating patients one at a time by priority. Earlier results are discarded. */
    public void startStepByStep(int doctors) {
        discardLastResult();
        stepRun = new HospitalSimulator(doctors).start(registry.all(), Strategy.PRIORITY);
    }

    public boolean isStepByStep() {
        return stepRun != null;
    }

    /**
     * Starts the treatment of the most urgent patient who has arrived; the earliest arrival wins a
     * tie. The clock moves to the moment a doctor and a patient are available. When nobody is left,
     * the last treatments are completed and the method returns null.
     */
    public Patient treatNext() {
        if (stepRun == null) {
            throw new IllegalStateException("Call startStepByStep first.");
        }
        Patient patient = null;
        if (stepRun.hasNext()) {
            patient = stepRun.treatNext();
        } else {
            stepRun.finish();
        }
        applyResult(stepRun.currentResult());
        return patient;
    }

    /** Remembers the result and copies each patient's status and waiting time to the registry. */
    private void applyResult(SimulationResult result) {
        lastResult = result;
        for (PatientRecord record : result.getRecords()) {
            registry.find(record.getPatientId()).updateTreatment(record.getStatus(), record.getWaitingTime());
        }
    }

    public StrategyComparison compare(int doctors) {
        return new StrategyComparison(registry.all(), doctors);
    }

    public PatientRegistry getRegistry() {
        return registry;
    }

    /** The latest run, or null if there is none for the current patients. */
    public SimulationResult getLastResult() {
        return lastResult;
    }

    private void discardLastResult() {
        lastResult = null;
        stepRun = null;
        for (Patient patient : registry.all()) {
            patient.resetTreatment();
        }
    }
}
