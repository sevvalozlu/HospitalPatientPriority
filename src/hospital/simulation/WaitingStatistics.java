package hospital.simulation;

/** Count, average and maximum of a group of waiting times, in minutes. */
public final class WaitingStatistics {
    private int count;
    private long total;
    private int maximum;

    void add(int waitingTime) {
        count++;
        total += waitingTime;
        maximum = Math.max(maximum, waitingTime);
    }

    public int getCount() {
        return count;
    }

    /** The average, or 0 when the group is empty. */
    public double getAverage() {
        return count == 0 ? 0.0 : (double) total / count;
    }

    public int getMaximum() {
        return maximum;
    }
}
