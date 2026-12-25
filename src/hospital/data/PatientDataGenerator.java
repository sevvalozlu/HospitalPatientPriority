package hospital.data;

import hospital.model.Patient;
import hospital.model.UrgencyLevel;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates fictional patients. The same count and seed always give the same patients, so every
 * published result can be reproduced.
 */
public class PatientDataGenerator {
    public static final int DEFAULT_COUNT = 120;
    public static final long DEFAULT_SEED = 2026L;
    public static final int MAX_COUNT = 200_000;

    /** Mean gap between two arrivals. Two doctors at this rate are slightly overloaded, so queues form. */
    private static final double MEAN_MINUTES_BETWEEN_ARRIVALS = 8.0;

    /** Percentage of patients at levels 1 to 5. */
    private static final int[] URGENCY_PERCENTAGES = {10, 15, 30, 25, 20};

    private static final String[] FIRST_NAMES = {
        "Ayse", "Mehmet", "Fatma", "Mustafa", "Emine", "Ahmet", "Zeynep", "Ali", "Elif", "Huseyin",
        "Emma", "Liam", "Sofia", "Noah", "Maria", "Lucas", "Anna", "David", "Laura", "Daniel"
    };
    private static final String[] LAST_NAMES = {
        "Yilmaz", "Kaya", "Demir", "Celik", "Sahin", "Yildiz", "Aydin", "Ozturk", "Arslan", "Dogan",
        "Smith", "Garcia", "Muller", "Rossi", "Novak", "Silva", "Brown", "Martin", "Jensen", "Kowalski"
    };

    private final Random random;

    public PatientDataGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Creates patients with consecutive IDs and random names, levels and arrival gaps.
     *
     * @param count    number of patients, from 1 to MAX_COUNT
     * @param firstId  ID of the first patient
     */
    public List<Patient> generate(int count, int firstId) {
        if (count < 1 || count > MAX_COUNT) {
            throw new IllegalArgumentException("Patient count must be between 1 and " + MAX_COUNT + ".");
        }
        if (firstId < 1 || firstId > Integer.MAX_VALUE - count) {
            throw new IllegalArgumentException("There are not enough patient IDs from " + firstId + ".");
        }
        List<Patient> patients = new ArrayList<>(count);
        int arrivalTime = 0;
        for (int i = 0; i < count; i++) {
            arrivalTime += nextArrivalGap();
            String name = pick(FIRST_NAMES) + " " + pick(LAST_NAMES);
            patients.add(new Patient(firstId + i, name, nextUrgency(), arrivalTime));
        }
        return patients;
    }

    /** Exponentially distributed gap, the usual model for independent arrivals. */
    private int nextArrivalGap() {
        // StrictMath gives the same result on every platform, which keeps the dataset reproducible.
        return (int) Math.round(-MEAN_MINUTES_BETWEEN_ARRIVALS * StrictMath.log(1.0 - random.nextDouble()));
    }

    private UrgencyLevel nextUrgency() {
        int roll = random.nextInt(100);
        int cumulative = 0;
        for (int i = 0; i < URGENCY_PERCENTAGES.length; i++) {
            cumulative += URGENCY_PERCENTAGES[i];
            if (roll < cumulative) {
                return UrgencyLevel.fromLevel(i + 1);
            }
        }
        throw new IllegalStateException("Urgency percentages must add up to 100.");
    }

    private String pick(String[] values) {
        return values[random.nextInt(values.length)];
    }

    /** Writes a dataset file. Arguments (all optional): file, count, seed. */
    public static void main(String[] args) throws IOException {
        Path file = Paths.get(args.length > 0 ? args[0] : "data/patients.csv");
        int count = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_COUNT;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_SEED;
        PatientCsvFile.save(file, new PatientDataGenerator(seed).generate(count, 1));
        System.out.println("Wrote " + count + " patients to " + file + " (seed " + seed + ").");
    }
}
