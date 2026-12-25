package hospital.model;

/**
 * A registered patient. Identity and arrival time never change. The urgency level can be
 * reassigned, and the treatment status and waiting time are filled in by a simulation run.
 */
public class Patient {
    /** Upper bound that keeps all simulated clock arithmetic safely inside an int. */
    public static final int MAX_ARRIVAL_TIME = 10_000_000;
    public static final int MAX_NAME_LENGTH = 40;

    private final int id;
    private final String name;
    private final int arrivalTime;
    private UrgencyLevel urgency;
    private TreatmentStatus status = TreatmentStatus.WAITING;
    private int waitingTime;

    /**
     * @param id           positive patient number
     * @param name         letters, spaces, apostrophes, dots and hyphens
     * @param urgency      triage level
     * @param arrivalTime  minutes since the simulation started
     */
    public Patient(int id, String name, UrgencyLevel urgency, int arrivalTime) {
        if (id <= 0) {
            throw new InvalidPatientException("Patient ID must be a positive number, but was " + id + ".");
        }
        if (arrivalTime < 0 || arrivalTime > MAX_ARRIVAL_TIME) {
            throw new InvalidPatientException("Arrival time must be between 0 and " + MAX_ARRIVAL_TIME
                    + " minutes, but was " + arrivalTime + ".");
        }
        this.id = id;
        this.name = validateName(name);
        this.arrivalTime = arrivalTime;
        setUrgency(urgency);
    }

    /** Returns the trimmed name, or throws if it is not acceptable. */
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidPatientException("Patient name must not be empty.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidPatientException("Patient name must have at most " + MAX_NAME_LENGTH + " characters.");
        }
        if (!trimmed.matches("\\p{L}[\\p{L}\\p{M} .'-]*")) {
            throw new InvalidPatientException(
                    "Patient name may contain only letters, spaces, dots, apostrophes and hyphens.");
        }
        return trimmed;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public final void setUrgency(UrgencyLevel urgency) {
        if (urgency == null) {
            throw new InvalidPatientException("Urgency level is required.");
        }
        this.urgency = urgency;
    }

    public TreatmentStatus getStatus() {
        return status;
    }

    /** Waiting time in minutes: final once treatment has started, otherwise the wait so far. */
    public int getWaitingTime() {
        return waitingTime;
    }

    /** Stores what a simulation run decided for this patient. */
    public void updateTreatment(TreatmentStatus newStatus, int newWaitingTime) {
        if (newStatus == null || newWaitingTime < 0) {
            throw new IllegalArgumentException("A status and a non-negative waiting time are required.");
        }
        this.status = newStatus;
        this.waitingTime = newWaitingTime;
    }

    /** Returns the patient to the state before any simulation run. */
    public void resetTreatment() {
        updateTreatment(TreatmentStatus.WAITING, 0);
    }

    @Override
    public String toString() {
        return "Patient #" + id + " " + name + " [" + urgency + ", arrival " + arrivalTime + ", " + status + "]";
    }
}
