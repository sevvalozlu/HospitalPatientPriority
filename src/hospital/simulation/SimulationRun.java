package hospital.simulation;

import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;
import hospital.model.PatientArrivalComparator;
import hospital.structures.BinaryMinHeap;
import hospital.structures.MergeSort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * One simulation in progress. Every call to treatNext starts exactly one treatment, so the same
 * code serves a complete run and the menu option that treats one patient at a time.
 * Treatment is never interrupted: a critical patient takes the next free doctor.
 */
public class SimulationRun {
    private final Strategy strategy;
    private final int doctors;
    private final WaitingLine waitingLine;
    private final BinaryMinHeap<Integer> doctorFreeTimes = new BinaryMinHeap<>(Comparator.naturalOrder());

    /** Patients in order of arrival. Those before nextArrival have already joined the waiting line. */
    private final List<Patient> arrivals;
    private int nextArrival;

    /**
     * The treated-patient log. Entries are only added at the end and read from the front, which is
     * exactly what Princeton's Queue offers, so the log always keeps the order of treatment.
     */
    private final Queue<Treatment> treatmentLog = new Queue<>();
    private int clock;
    private int lastFinish;

    SimulationRun(List<Patient> patients, Strategy strategy, int doctors) {
        this.strategy = strategy;
        this.doctors = doctors;
        this.waitingLine = strategy.newWaitingLine();
        this.arrivals = MergeSort.sorted(patients, new PatientArrivalComparator());
        for (int i = 0; i < doctors; i++) {
            doctorFreeTimes.insert(0);
        }
    }

    /** True while at least one patient has not been treated yet. */
    public boolean hasNext() {
        return nextArrival < arrivals.size() || !waitingLine.isEmpty();
    }

    /** The minute at which the next treatment can start. */
    int nextStartTime() {
        // The clock never goes back, even if the free doctor has been idle for a while.
        int time = Math.max(clock, doctorFreeTimes.peekMin());
        return waitingLine.isEmpty() ? Math.max(time, arrivals.get(nextArrival).getArrivalTime()) : time;
    }

    /** Moves the clock to the next treatment start and returns the patient chosen by the strategy. */
    public Patient treatNext() {
        if (!hasNext()) {
            throw new NoSuchElementException("Every patient has been treated.");
        }
        clock = nextStartTime();
        // Only patients who have arrived by now may join the line and be chosen.
        while (nextArrival < arrivals.size() && arrivals.get(nextArrival).getArrivalTime() <= clock) {
            waitingLine.add(arrivals.get(nextArrival++));
        }
        Patient patient = waitingLine.removeNext();
        int finishTime = clock + patient.getUrgency().getTreatmentMinutes();
        doctorFreeTimes.removeMin();
        doctorFreeTimes.insert(finishTime);
        treatmentLog.enqueue(new Treatment(patient, clock));
        lastFinish = Math.max(lastFinish, finishTime);
        return patient;
    }

    /** Adds a patient who is registered during the run. */
    void addPatient(Patient patient) {
        PatientArrivalComparator order = new PatientArrivalComparator();
        int position = arrivals.size();
        while (position > nextArrival && order.compare(patient, arrivals.get(position - 1)) < 0) {
            position--;
        }
        arrivals.add(position, patient);
    }

    /** Moves the clock to the end of the last treatment. Only allowed when nobody is left to treat. */
    void finish() {
        if (hasNext()) {
            throw new IllegalStateException("There are still patients to treat.");
        }
        clock = Math.max(clock, lastFinish);
    }

    /** The situation at the current minute. */
    SimulationResult currentResult() {
        return resultAt(clock);
    }

    /** The situation at stopTime, which must not be before the latest treatment start. */
    SimulationResult resultAt(int stopTime) {
        List<PatientRecord> records = new ArrayList<>(arrivals.size());
        for (Treatment treatment : treatmentLog) {
            records.add(PatientRecord.started(treatment.patient, treatment.startTime, stopTime));
        }
        boolean finished = !hasNext() && lastFinish <= stopTime;
        if (hasNext()) {
            addNotStarted(records, stopTime);
        }
        return new SimulationResult(strategy, doctors, records, finished ? lastFinish : stopTime);
    }

    private void addNotStarted(List<PatientRecord> records, int stopTime) {
        Set<Integer> startedIds = new HashSet<>();
        for (Treatment treatment : treatmentLog) {
            startedIds.add(treatment.patient.getId());
        }
        for (Patient patient : arrivals) {
            if (!startedIds.contains(patient.getId())) {
                records.add(PatientRecord.notStarted(patient, stopTime));
            }
        }
    }

    /** One entry of the treated-patient log. */
    private static final class Treatment {
        private final Patient patient;
        private final int startTime;

        private Treatment(Patient patient, int startTime) {
            this.patient = patient;
            this.startTime = startTime;
        }
    }
}
