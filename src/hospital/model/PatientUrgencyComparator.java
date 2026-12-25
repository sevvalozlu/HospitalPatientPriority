package hospital.model;

import java.util.Comparator;

/**
 * Orders patients for treatment: lower urgency number first, then earlier arrival.
 * The patient ID is the last tie-breaker. MinPQ is not stable, so without it two patients with
 * the same level and the same arrival minute could come out in an unpredictable order.
 */
public class PatientUrgencyComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        int byUrgency = Integer.compare(a.getUrgency().getLevel(), b.getUrgency().getLevel());
        if (byUrgency != 0) {
            return byUrgency;
        }
        int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
        return byArrival != 0 ? byArrival : Integer.compare(a.getId(), b.getId());
    }
}
