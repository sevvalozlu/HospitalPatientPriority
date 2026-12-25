package hospital.model;

import java.util.Comparator;

/** Orders patients by arrival time, then by ID. This is the order in which they enter the hospital. */
public class PatientArrivalComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
        return byArrival != 0 ? byArrival : Integer.compare(a.getId(), b.getId());
    }
}
