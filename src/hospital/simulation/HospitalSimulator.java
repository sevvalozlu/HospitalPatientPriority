package hospital.simulation;

import hospital.model.Patient;

import java.util.List;

/**
 * Event-driven simulation of an emergency department. The clock jumps from one treatment start
 * to the next. The steps themselves are in SimulationRun.
 */
public class HospitalSimulator {
    /** Pass as the stop time to run until every patient has been treated. */
    public static final int RUN_TO_END = Integer.MAX_VALUE;
    public static final int DEFAULT_DOCTORS = 2;
    public static final int MAX_DOCTORS = 100;

    private final int doctors;

    public HospitalSimulator(int doctors) {
        if (doctors < 1 || doctors > MAX_DOCTORS) {
            throw new IllegalArgumentException("Number of doctors must be between 1 and " + MAX_DOCTORS + ".");
        }
        this.doctors = doctors;
    }

    /** Prepares a run that the caller advances one patient at a time. */
    public SimulationRun start(List<Patient> patients, Strategy strategy) {
        return new SimulationRun(patients, strategy, doctors);
    }

    public SimulationResult run(List<Patient> patients, Strategy strategy) {
        return run(patients, strategy, RUN_TO_END);
    }

    /**
     * Simulates the patients without changing them, so the same list can be given to both strategies.
     *
     * @param stopTime  last minute at which a treatment may start, or RUN_TO_END
     */
    public SimulationResult run(List<Patient> patients, Strategy strategy, int stopTime) {
        if (stopTime < 0) {
            throw new IllegalArgumentException("Stop time must not be negative.");
        }
        SimulationRun run = start(patients, strategy);
        while (run.hasNext() && run.nextStartTime() <= stopTime) {
            run.treatNext();
        }
        return run.resultAt(stopTime);
    }
}
