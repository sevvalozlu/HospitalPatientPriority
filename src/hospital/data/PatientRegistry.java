package hospital.data;

import edu.princeton.cs.algs4.SeparateChainingHashST;
import hospital.model.InvalidPatientException;
import hospital.model.Patient;
import hospital.structures.MergeSort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stores the registered patients in Princeton's hash symbol table, keyed by ID, so that a lookup
 * takes constant time on average. (algs4 publishes the textbook's HashST under the name
 * SeparateChainingHashST.)
 */
public class PatientRegistry {
    private SeparateChainingHashST<Integer, Patient> patientsById = new SeparateChainingHashST<>();
    private int highestId;

    /** Adds a patient, or throws if the ID is already taken. */
    public void add(Patient patient) {
        if (patientsById.contains(patient.getId())) {
            throw new InvalidPatientException("Patient ID " + patient.getId() + " is already registered.");
        }
        patientsById.put(patient.getId(), patient);
        highestId = Math.max(highestId, patient.getId());
    }

    /** Returns the patient with this ID, or null if there is none. */
    public Patient find(int id) {
        return patientsById.get(id);
    }

    public int size() {
        return patientsById.size();
    }

    public boolean isEmpty() {
        return patientsById.isEmpty();
    }

    /** The next unused ID after the highest one in use. */
    public int nextId() {
        if (highestId == Integer.MAX_VALUE) {
            throw new InvalidPatientException("No higher patient ID is available. Enter an unused ID.");
        }
        return highestId + 1;
    }

    public void clear() {
        patientsById = new SeparateChainingHashST<>();
        highestId = 0;
    }

    /** All patients ordered by ID. A hash table has no useful order of its own. */
    public List<Patient> all() {
        List<Patient> patients = new ArrayList<>();
        for (Integer id : patientsById.keys()) {
            patients.add(patientsById.get(id));
        }
        return MergeSort.sorted(patients, Comparator.comparingInt(Patient::getId));
    }
}
