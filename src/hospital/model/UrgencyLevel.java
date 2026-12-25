package hospital.model;

/** The five triage levels. A lower number means a higher medical priority. */
public enum UrgencyLevel {
    CRITICAL(1, "Critical", 30),
    VERY_URGENT(2, "Very urgent", 25),
    URGENT(3, "Urgent", 20),
    STANDARD(4, "Standard", 15),
    NON_URGENT(5, "Non-urgent", 10);

    private final int level;
    private final String description;
    private final int treatmentMinutes;

    UrgencyLevel(int level, String description, int treatmentMinutes) {
        this.level = level;
        this.description = description;
        this.treatmentMinutes = treatmentMinutes;
    }

    public int getLevel() {
        return level;
    }

    public String getDescription() {
        return description;
    }

    /**
     * The treatment-time model. The duration depends only on the urgency level, so a patient
     * takes exactly as long under the priority strategy as under the FIFO strategy.
     */
    public int getTreatmentMinutes() {
        return treatmentMinutes;
    }

    /** Converts a number from 1 to 5 to its level, or throws if it is out of range. */
    public static UrgencyLevel fromLevel(int level) {
        for (UrgencyLevel candidate : values()) {
            if (candidate.level == level) {
                return candidate;
            }
        }
        throw new InvalidPatientException("Urgency level must be between 1 and 5, but was " + level + ".");
    }

    @Override
    public String toString() {
        return level + " - " + description;
    }
}
