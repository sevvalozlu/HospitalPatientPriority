package hospital.model;

/** Where a patient is in the treatment process. */
public enum TreatmentStatus {
    /** The simulation was stopped before this patient's arrival time. */
    NOT_ARRIVED("Not arrived"),
    WAITING("Waiting"),
    IN_TREATMENT("In treatment"),
    TREATED("Treated");

    private final String label;

    TreatmentStatus(String label) {
        this.label = label;
    }

    /** True once a doctor has started, which is when the waiting time becomes final. */
    public boolean hasStarted() {
        return this == IN_TREATMENT || this == TREATED;
    }

    @Override
    public String toString() {
        return label;
    }
}
