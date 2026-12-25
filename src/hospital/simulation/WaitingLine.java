package hospital.simulation;

import hospital.model.Patient;

/** Patients who have arrived and are waiting. The implementation decides who is treated next. */
public interface WaitingLine {
    void add(Patient patient);

    /** Removes and returns the next patient, or throws NoSuchElementException if nobody is waiting. */
    Patient removeNext();

    boolean isEmpty();
}
