package hospital.simulation;

/** The two patient-processing strategies that the project compares. */
public enum Strategy {
    PRIORITY("Priority Queue"),
    FIFO("FIFO Queue");

    private final String label;

    Strategy(String label) {
        this.label = label;
    }

    /** Creates an empty waiting line that follows this strategy. */
    WaitingLine newWaitingLine() {
        return this == PRIORITY ? new PriorityWaitingLine() : new FifoWaitingLine();
    }

    @Override
    public String toString() {
        return label;
    }
}
