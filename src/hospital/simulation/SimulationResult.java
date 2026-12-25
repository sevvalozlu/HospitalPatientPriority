package hospital.simulation;

import edu.princeton.cs.algs4.MaxPQ;
import hospital.model.TreatmentStatus;
import hospital.model.UrgencyLevel;
import hospital.structures.MergeSort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The outcome of one simulation run. Averages and maximums cover the patients whose treatment
 * has started, because only their waiting time is final.
 */
public final class SimulationResult {
    private final Strategy strategy;
    private final int doctors;
    private final int endTime;
    private final List<PatientRecord> records;
    private final WaitingStatistics overall = new WaitingStatistics();
    private final Map<UrgencyLevel, WaitingStatistics> byUrgency = new EnumMap<>(UrgencyLevel.class);

    /**
     * @param records  one record per patient: treated patients in treatment order, then the others
     * @param endTime  the simulated minute at which the run ended
     */
    SimulationResult(Strategy strategy, int doctors, List<PatientRecord> records, int endTime) {
        this.strategy = strategy;
        this.doctors = doctors;
        this.endTime = endTime;
        this.records = Collections.unmodifiableList(new ArrayList<>(records));
        for (UrgencyLevel level : UrgencyLevel.values()) {
            byUrgency.put(level, new WaitingStatistics());
        }
        for (PatientRecord record : records) {
            if (record.getStatus().hasStarted()) {
                overall.add(record.getWaitingTime());
                byUrgency.get(record.getUrgency()).add(record.getWaitingTime());
            }
        }
    }

    public Strategy getStrategy() {
        return strategy;
    }

    public int getDoctors() {
        return doctors;
    }

    /** Total simulation time: the minute the last treatment ended, or the requested stop time. */
    public int getEndTime() {
        return endTime;
    }

    public List<PatientRecord> getRecords() {
        return records;
    }

    public WaitingStatistics getOverall() {
        return overall;
    }

    public WaitingStatistics getStatistics(UrgencyLevel level) {
        return byUrgency.get(level);
    }

    public List<PatientRecord> withStatus(TreatmentStatus status) {
        List<PatientRecord> matches = new ArrayList<>();
        for (PatientRecord record : records) {
            if (record.getStatus() == status) {
                matches.add(record);
            }
        }
        return matches;
    }

    /** Treated patients sorted by waiting time, longest first. Equal waits keep the treatment order. */
    public List<PatientRecord> treatedByWaitingTime() {
        return MergeSort.sorted(withStatus(TreatmentStatus.TREATED),
                Comparator.comparingInt(PatientRecord::getWaitingTime).reversed());
    }

    /** Critical patients whose treatment started, in treatment order. */
    public List<PatientRecord> criticalPatients() {
        List<PatientRecord> matches = new ArrayList<>();
        for (PatientRecord record : records) {
            if (record.getUrgency() == UrgencyLevel.CRITICAL && record.getStatus().hasStarted()) {
                matches.add(record);
            }
        }
        return matches;
    }

    /**
     * The patients with the longest waits, longest first. Princeton's MaxPQ fits because only the
     * top few are needed: it avoids sorting every record.
     */
    public List<PatientRecord> longestWaits(int limit) {
        Comparator<PatientRecord> byWait = Comparator.comparingInt(PatientRecord::getWaitingTime);
        // On equal waits the lower patient ID comes out first, so the report is reproducible.
        MaxPQ<PatientRecord> queue = new MaxPQ<>(
                byWait.thenComparing(PatientRecord::getPatientId, Comparator.reverseOrder()));
        for (PatientRecord record : records) {
            if (record.getStatus().hasStarted()) {
                queue.insert(record);
            }
        }
        List<PatientRecord> longest = new ArrayList<>();
        while (longest.size() < limit && !queue.isEmpty()) {
            longest.add(queue.delMax());
        }
        return longest;
    }
}
