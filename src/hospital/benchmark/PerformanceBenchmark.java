package hospital.benchmark;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.data.PatientDataGenerator;
import hospital.data.PatientRegistry;
import hospital.model.Patient;
import hospital.model.PatientUrgencyComparator;
import hospital.simulation.HospitalSimulator;
import hospital.simulation.Strategy;
import hospital.structures.BinaryMinHeap;
import hospital.structures.MergeSort;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Measures execution time for growing datasets. Every value is the median of several runs after a
 * warm-up, which limits the influence of just-in-time compilation and garbage collection.
 */
public class PerformanceBenchmark {
    private static final int[] SIZES = {100, 1_000, 10_000, 100_000};
    private static final int REPETITIONS = 15;
    private static final int WARM_UP_SIZE = 5_000;
    private static final int WARM_UP_ROUNDS = 40;

    /** Results are added here so that the compiler cannot remove the measured work as unused. */
    private long sink;

    public static void main(String[] args) {
        new PerformanceBenchmark().run(System.out);
    }

    public void run(PrintStream out) {
        for (int i = 0; i < WARM_UP_ROUNDS; i++) {
            measureOnce(shuffledPatients(WARM_UP_SIZE));
        }
        String[] names = {"MinPQ insert", "MinPQ remove", "BinaryMinHeap insert", "BinaryMinHeap remove",
            "Queue insert", "Queue remove", "Hash table lookup", "Merge sort", "Priority simulation", "FIFO simulation"};
        double[][] medians = new double[SIZES.length][];
        for (int s = 0; s < SIZES.length; s++) {
            medians[s] = measureMedians(shuffledPatients(SIZES[s]), names.length);
        }
        out.println("Average time per patient in nanoseconds (median of " + REPETITIONS + " runs)");
        printTable(out, names, medians, 1.0, "%12.1f");
        out.println();
        out.println("Total time for all patients in milliseconds");
        printTable(out, names, medians, 1e-6, "%12.3f");
        if (sink == 0) {
            out.println("Unexpected: the benchmark did no work.");
        }
    }

    private void printTable(PrintStream out, String[] names, double[][] medians, double scale, String format) {
        StringBuilder header = new StringBuilder(String.format(Locale.ROOT, "%-22s", "Operation"));
        for (int size : SIZES) {
            header.append(String.format(Locale.ROOT, "%12s", "N=" + size));
        }
        out.println(header);
        for (int op = 0; op < names.length; op++) {
            StringBuilder row = new StringBuilder(String.format(Locale.ROOT, "%-22s", names[op]));
            for (int s = 0; s < SIZES.length; s++) {
                // In the per-patient table (scale 1) the total is divided by N.
                double value = scale == 1.0 ? medians[s][op] / SIZES[s] : medians[s][op] * scale;
                row.append(String.format(Locale.ROOT, format, value));
            }
            out.println(row);
        }
    }

    /** Random insertion order: the average case for a heap, rather than an already sorted one. */
    private static List<Patient> shuffledPatients(int size) {
        List<Patient> patients = new PatientDataGenerator(PatientDataGenerator.DEFAULT_SEED).generate(size, 1);
        Collections.shuffle(patients, new Random(7));
        return patients;
    }

    private double[] measureMedians(List<Patient> patients, int operations) {
        long[][] times = new long[operations][REPETITIONS];
        for (int r = 0; r < REPETITIONS; r++) {
            long[] once = measureOnce(patients);
            for (int op = 0; op < operations; op++) {
                times[op][r] = once[op];
            }
        }
        double[] medians = new double[operations];
        for (int op = 0; op < operations; op++) {
            Arrays.sort(times[op]);
            medians[op] = times[op][REPETITIONS / 2];
        }
        return medians;
    }

    /** Total nanoseconds of each operation for all patients, in the order of the names in run. */
    private long[] measureOnce(List<Patient> patients) {
        PatientUrgencyComparator order = new PatientUrgencyComparator();
        MinPQ<Patient> minPQ = new MinPQ<>(order);
        BinaryMinHeap<Patient> heap = new BinaryMinHeap<>(order);
        Queue<Patient> queue = new Queue<>();
        PatientRegistry registry = new PatientRegistry();
        for (Patient p : patients) {
            registry.add(p);
        }
        HospitalSimulator simulator = new HospitalSimulator(HospitalSimulator.DEFAULT_DOCTORS);
        return new long[] {
            time(() -> patients.forEach(minPQ::insert)),
            time(() -> {
                while (!minPQ.isEmpty()) {
                    sink += minPQ.delMin().getId();
                }
            }),
            time(() -> patients.forEach(heap::insert)),
            time(() -> {
                while (!heap.isEmpty()) {
                    sink += heap.removeMin().getId();
                }
            }),
            time(() -> patients.forEach(queue::enqueue)),
            time(() -> {
                while (!queue.isEmpty()) {
                    sink += queue.dequeue().getId();
                }
            }),
            time(() -> {
                for (Patient p : patients) {
                    sink += registry.find(p.getId()).getArrivalTime();
                }
            }),
            time(() -> sink += MergeSort.sorted(patients, order).get(0).getId()),
            time(() -> sink += simulator.run(patients, Strategy.PRIORITY).getEndTime()),
            time(() -> sink += simulator.run(patients, Strategy.FIFO).getEndTime()),
        };
    }

    private static long time(Runnable work) {
        long start = System.nanoTime();
        work.run();
        return System.nanoTime() - start;
    }
}
