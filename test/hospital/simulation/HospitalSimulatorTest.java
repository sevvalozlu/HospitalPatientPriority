package hospital.simulation;

import hospital.data.PatientDataGenerator;
import hospital.model.Patient;
import hospital.model.PatientUrgencyComparator;
import hospital.model.TreatmentStatus;
import hospital.model.UrgencyLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Simulation of both strategies")
class HospitalSimulatorTest {
    private static Patient patient(int id, int level, int arrival) {
        return new Patient(id, "Test Patient", UrgencyLevel.fromLevel(level), arrival);
    }

    private static List<Integer> order(SimulationResult result) {
        List<Integer> ids = new ArrayList<>();
        result.getRecords().forEach(r -> ids.add(r.getPatientId()));
        return ids;
    }

    private static Map<Integer, Integer> waits(SimulationResult result) {
        Map<Integer, Integer> waits = new HashMap<>();
        result.getRecords().forEach(r -> waits.put(r.getPatientId(), r.getWaitingTime()));
        return waits;
    }

    /** Four patients, one doctor. The expected values below were worked out by hand. */
    private static List<Patient> smallDataset() {
        return List.of(patient(1, 5, 0), patient(2, 4, 2), patient(3, 1, 5), patient(4, 3, 8));
    }

    @Test
    @DisplayName("S3 Priority Queue: hand-calculated order and waiting times")
    void priorityByHand() {
        // #1 0-10, #3 10-40, #4 40-60, #2 60-75
        SimulationResult r = new HospitalSimulator(1).run(smallDataset(), Strategy.PRIORITY);
        assertEquals(List.of(1, 3, 4, 2), order(r));
        assertEquals(Map.of(1, 0, 2, 58, 3, 5, 4, 32), waits(r));
        assertEquals(95 / 4.0, r.getOverall().getAverage());
        assertEquals(58, r.getOverall().getMaximum());
        assertEquals(5.0, r.getStatistics(UrgencyLevel.CRITICAL).getAverage());
        assertEquals(0, r.getStatistics(UrgencyLevel.VERY_URGENT).getCount());
        assertEquals(75, r.getEndTime());
    }

    @Test
    @DisplayName("S3 FIFO Queue: hand-calculated order and waiting times")
    void fifoByHand() {
        // #1 0-10, #2 10-25, #3 25-55, #4 55-75
        SimulationResult r = new HospitalSimulator(1).run(smallDataset(), Strategy.FIFO);
        assertEquals(List.of(1, 2, 3, 4), order(r));
        assertEquals(Map.of(1, 0, 2, 8, 3, 20, 4, 47), waits(r));
        assertEquals(75 / 4.0, r.getOverall().getAverage());
        assertEquals(75, r.getEndTime());
    }

    @Test
    @DisplayName("S2 Identical urgency: both strategies treat by arrival time, then ID")
    void identicalUrgency() {
        List<Patient> patients = List.of(patient(4, 3, 7), patient(3, 3, 1), patient(2, 3, 7), patient(1, 3, 3));
        for (Strategy strategy : Strategy.values()) {
            assertEquals(List.of(3, 1, 2, 4), order(new HospitalSimulator(1).run(patients, strategy)));
        }
    }

    @Test
    @DisplayName("S4 Nobody is treated before arrival, and idle time is skipped")
    void arrivalTimes() {
        List<Patient> patients = List.of(patient(1, 5, 10), patient(2, 1, 100));
        SimulationResult r = new HospitalSimulator(1).run(patients, Strategy.PRIORITY);
        assertEquals(10, r.getRecords().get(0).getStartTime());
        assertEquals(100, r.getRecords().get(1).getStartTime());
        assertEquals(0, r.getOverall().getMaximum());
        assertEquals(130, r.getEndTime());
    }

    @Test
    @DisplayName("S4 Two doctors work in parallel")
    void twoDoctors() {
        // Doctor A: #1 0-30. Doctor B: #2 0-10, #3 10-25, #4 25-45.
        List<Patient> patients = List.of(patient(1, 1, 0), patient(2, 5, 0), patient(3, 4, 0), patient(4, 3, 12));
        SimulationResult r = new HospitalSimulator(2).run(patients, Strategy.FIFO);
        assertEquals(Map.of(1, 0, 2, 0, 3, 10, 4, 13), waits(r));
        assertEquals(45, r.getEndTime());
    }

    @Test
    @DisplayName("S4 Stopping early gives every status and the wait so far")
    void stopEarly() {
        List<Patient> patients = new ArrayList<>(smallDataset());
        patients.add(patient(5, 2, 90));
        SimulationResult r = new HospitalSimulator(1).run(patients, Strategy.PRIORITY, 20);
        Map<Integer, TreatmentStatus> statuses = new HashMap<>();
        r.getRecords().forEach(x -> statuses.put(x.getPatientId(), x.getStatus()));
        assertEquals(Map.of(1, TreatmentStatus.TREATED, 3, TreatmentStatus.IN_TREATMENT, 2, TreatmentStatus.WAITING,
                4, TreatmentStatus.WAITING, 5, TreatmentStatus.NOT_ARRIVED), statuses);
        assertEquals(Map.of(1, 0, 3, 5, 2, 18, 4, 12, 5, 0), waits(r));
        assertEquals(2, r.getOverall().getCount());
        assertEquals(20, r.getEndTime());
    }

    @Test
    @DisplayName("S5 An empty dataset gives an empty result; empty lines throw")
    void emptyQueues() {
        for (Strategy strategy : Strategy.values()) {
            SimulationResult r = new HospitalSimulator(1).run(Collections.emptyList(), strategy);
            assertEquals(0, r.getRecords().size());
            assertEquals(0.0, r.getOverall().getAverage());
            assertEquals(0, r.getEndTime());
            assertTrue(r.longestWaits(5).isEmpty());
            assertTrue(strategy.newWaitingLine().isEmpty());
            assertThrows(NoSuchElementException.class, () -> strategy.newWaitingLine().removeNext());
        }
    }

    @Test
    @DisplayName("S6 Invalid doctors and stop times are rejected")
    void invalidSettings() {
        assertThrows(IllegalArgumentException.class, () -> new HospitalSimulator(0));
        assertThrows(IllegalArgumentException.class,
                () -> new HospitalSimulator(1).run(smallDataset(), Strategy.FIFO, -1));
    }

    @Test
    @DisplayName("Longest waits come out in descending order (MaxPQ)")
    void longestWaits() {
        SimulationResult r = new HospitalSimulator(1).run(smallDataset(), Strategy.PRIORITY);
        List<Integer> ids = new ArrayList<>();
        r.longestWaits(3).forEach(x -> ids.add(x.getPatientId()));
        assertEquals(List.of(2, 4, 3), ids);
    }

    @Test
    @DisplayName("Treated patients can be sorted by waiting time; equal waits keep the treatment order")
    void treatedByWaitingTime() {
        List<Integer> ids = new ArrayList<>();
        new HospitalSimulator(1).run(smallDataset(), Strategy.PRIORITY).treatedByWaitingTime()
                .forEach(x -> ids.add(x.getPatientId()));
        assertEquals(List.of(2, 4, 3, 1), ids); // Waits: 58, 32, 5, 0.

        // Three doctors: nobody waits. Only the two treatments that ended by minute 26 are included.
        ids.clear();
        new HospitalSimulator(3).run(List.of(patient(1, 5, 9), patient(2, 5, 3), patient(3, 1, 20)), Strategy.FIFO, 26)
                .treatedByWaitingTime().forEach(x -> ids.add(x.getPatientId()));
        assertEquals(List.of(2, 1), ids);
    }

    @Test
    @DisplayName("S7 300 random datasets match an independent minute-by-minute simulation")
    void matchesMinuteByMinuteSimulation() {
        Random random = new Random(11);
        for (int round = 0; round < 300; round++) {
            List<Patient> patients = new ArrayList<>();
            int count = 1 + random.nextInt(40);
            for (int id = 1; id <= count; id++) {
                patients.add(patient(id, 1 + random.nextInt(5), random.nextInt(300)));
            }
            int doctors = 1 + random.nextInt(4);
            for (Strategy strategy : Strategy.values()) {
                assertEquals(minuteByMinute(patients, strategy, doctors),
                        waits(new HospitalSimulator(doctors).run(patients, strategy)));
            }
        }
    }

    /** Deliberately simple: steps through every minute and scans plain lists, with no queue or heap. */
    private static Map<Integer, Integer> minuteByMinute(List<Patient> patients, Strategy strategy, int doctors) {
        List<Patient> untreated = new ArrayList<>(patients);
        int[] freeAt = new int[doctors];
        Map<Integer, Integer> waits = new HashMap<>();
        for (int minute = 0; !untreated.isEmpty(); minute++) {
            for (int d = 0; d < doctors; d++) {
                Patient best = null;
                for (Patient p : untreated) {
                    if (freeAt[d] <= minute && p.getArrivalTime() <= minute && (best == null || isBefore(p, best, strategy))) {
                        best = p;
                    }
                }
                if (best != null) {
                    untreated.remove(best);
                    waits.put(best.getId(), minute - best.getArrivalTime());
                    freeAt[d] = minute + best.getUrgency().getTreatmentMinutes();
                }
            }
        }
        return waits;
    }

    private static boolean isBefore(Patient a, Patient b, Strategy strategy) {
        if (strategy == Strategy.PRIORITY && a.getUrgency() != b.getUrgency()) {
            return a.getUrgency().getLevel() < b.getUrgency().getLevel();
        }
        return a.getArrivalTime() != b.getArrivalTime() ? a.getArrivalTime() < b.getArrivalTime() : a.getId() < b.getId();
    }

    @Test
    @DisplayName("S7 100 to 100,000 patients: all treated once, never too early, same dataset")
    void largeDatasets() {
        for (int size : new int[] {100, 1_000, 10_000, 100_000}) {
            List<Patient> patients = new PatientDataGenerator(size).generate(size, 1);
            String before = patients.toString();
            StrategyComparison comparison = new StrategyComparison(patients, 2);
            assertEquals(before, patients.toString(), "the simulation must not change the dataset");
            for (SimulationResult r : List.of(comparison.getPriority(), comparison.getFifo())) {
                assertEquals(size, r.withStatus(TreatmentStatus.TREATED).size());
                assertEquals(size, waits(r).size());
                for (PatientRecord p : r.getRecords()) {
                    assertTrue(p.getStartTime() >= p.getArrivalTime());
                    assertEquals(p.getStartTime() - p.getArrivalTime(), p.getWaitingTime());
                    assertEquals(p.getUrgency().getTreatmentMinutes(), p.getFinishTime() - p.getStartTime());
                }
            }
        }
    }

    @Test
    @DisplayName("S3 If everyone arrives together, treatment follows the comparator exactly")
    void simultaneousArrival() {
        List<Patient> patients = new ArrayList<>();
        Random random = new Random(2);
        for (int id = 1; id <= 200; id++) {
            patients.add(patient(id, 1 + random.nextInt(5), 0));
        }
        List<Patient> expected = new ArrayList<>(patients);
        expected.sort(new PatientUrgencyComparator());
        List<Integer> expectedIds = new ArrayList<>();
        expected.forEach(p -> expectedIds.add(p.getId()));
        assertEquals(expectedIds, order(new HospitalSimulator(3).run(patients, Strategy.PRIORITY)));
    }

    @Test
    @DisplayName("Processing updates the patients; changing the data clears the old results")
    void hospitalSystemState() {
        HospitalSystem hospital = new HospitalSystem();
        hospital.replaceAll(smallDataset());
        hospital.process(Strategy.PRIORITY, 1, HospitalSimulator.RUN_TO_END);
        Patient second = hospital.getRegistry().find(2);
        assertEquals(TreatmentStatus.TREATED, second.getStatus());
        assertEquals(58, second.getWaitingTime());

        hospital.assignUrgency(2, UrgencyLevel.CRITICAL);
        assertNull(hospital.getLastResult());
        assertEquals(TreatmentStatus.WAITING, second.getStatus());
        assertEquals(0, second.getWaitingTime());
        hospital.process(Strategy.PRIORITY, 1, HospitalSimulator.RUN_TO_END);
        assertEquals(8, second.getWaitingTime());
    }

    @Test
    @DisplayName("S3 Treat next patient: always the most urgent, then the earliest arrival")
    void treatNextByHand() {
        HospitalSystem hospital = new HospitalSystem();
        hospital.replaceAll(smallDataset());
        hospital.startStepByStep(1);
        assertEquals(1, hospital.treatNext().getId());
        assertEquals(TreatmentStatus.NOT_ARRIVED, hospital.getRegistry().find(3).getStatus());
        assertEquals(3, hospital.treatNext().getId());
        assertEquals(TreatmentStatus.TREATED, hospital.getRegistry().find(1).getStatus());
        assertEquals(TreatmentStatus.IN_TREATMENT, hospital.getRegistry().find(3).getStatus());
        assertEquals(TreatmentStatus.WAITING, hospital.getRegistry().find(2).getStatus());
        assertEquals(10, hospital.getLastResult().getEndTime());
        assertEquals(4, hospital.treatNext().getId());
        assertEquals(2, hospital.treatNext().getId());
        assertNull(hospital.treatNext());
        assertEquals(4, hospital.getLastResult().withStatus(TreatmentStatus.TREATED).size());
        assertEquals(75, hospital.getLastResult().getEndTime());
    }

    @Test
    @DisplayName("S7 Treating 1,000 patients one at a time gives the same result as a complete run")
    void treatNextMatchesCompleteRun() {
        List<Patient> patients = new PatientDataGenerator(4).generate(1_000, 1);
        SimulationResult complete = new HospitalSimulator(2).run(patients, Strategy.PRIORITY);
        HospitalSystem hospital = new HospitalSystem();
        hospital.replaceAll(patients);
        hospital.startStepByStep(2);
        while (hospital.treatNext() != null) {
            assertTrue(hospital.isStepByStep());
        }
        assertEquals(order(complete), order(hospital.getLastResult()));
        assertEquals(waits(complete), waits(hospital.getLastResult()));
        assertEquals(complete.getEndTime(), hospital.getLastResult().getEndTime());
    }

    @Test
    @DisplayName("S4 A critical patient registered between two treatments is treated next")
    void registerBetweenTreatments() {
        HospitalSystem hospital = new HospitalSystem();
        hospital.replaceAll(smallDataset());
        hospital.startStepByStep(1);
        hospital.treatNext();
        hospital.treatNext();
        hospital.register(9, "New Patient", UrgencyLevel.CRITICAL, 30);
        assertEquals(TreatmentStatus.NOT_ARRIVED, hospital.getRegistry().find(9).getStatus());
        assertEquals(9, hospital.treatNext().getId());
        assertEquals(10, hospital.getRegistry().find(9).getWaitingTime());
        assertEquals(5, hospital.getRegistry().find(3).getWaitingTime());
        // A change of urgency starts everything again.
        hospital.assignUrgency(2, UrgencyLevel.CRITICAL);
        assertNull(hospital.getLastResult());
        assertThrows(IllegalStateException.class, hospital::treatNext);
    }
}
