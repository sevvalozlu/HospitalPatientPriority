package hospital.simulation;

import edu.princeton.cs.algs4.MinPQ;
import hospital.model.Patient;
import hospital.model.PatientUrgencyComparator;

/** Most urgent patient first, using Princeton's MinPQ. Add and remove take O(log N). */
public class PriorityWaitingLine implements WaitingLine {
    private final MinPQ<Patient> queue = new MinPQ<>(new PatientUrgencyComparator());

    @Override
    public void add(Patient patient) {
        queue.insert(patient);
    }

    @Override
    public Patient removeNext() {
        return queue.delMin();
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
