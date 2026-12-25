package hospital.simulation;

import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;

/** First come, first served, using Princeton's linked-list Queue. Add and remove take O(1). */
public class FifoWaitingLine implements WaitingLine {
    private final Queue<Patient> queue = new Queue<>();

    @Override
    public void add(Patient patient) {
        queue.enqueue(patient);
    }

    @Override
    public Patient removeNext() {
        return queue.dequeue();
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
