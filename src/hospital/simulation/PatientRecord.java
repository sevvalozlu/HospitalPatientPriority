package hospital.simulation;

import hospital.model.Patient;
import hospital.model.TreatmentStatus;
import hospital.model.UrgencyLevel;

/**
 * Immutable outcome of one simulation run for one patient. It copies the patient's data, so a
 * result stays correct even if the patient's urgency is changed afterwards.
 */
public final class PatientRecord {
    /** Start and finish time of a patient whose treatment has not started. */
    public static final int NOT_STARTED = -1;

    private final int patientId;
    private final String patientName;
    private final UrgencyLevel urgency;
    private final int arrivalTime;
    private final TreatmentStatus status;
    private final int startTime;
    private final int finishTime;
    private final int waitingTime;

    private PatientRecord(Patient patient, TreatmentStatus status, int startTime, int finishTime, int waitingTime) {
        this.patientId = patient.getId();
        this.patientName = patient.getName();
        this.urgency = patient.getUrgency();
        this.arrivalTime = patient.getArrivalTime();
        this.status = status;
        this.startTime = startTime;
        this.finishTime = finishTime;
        this.waitingTime = waitingTime;
    }

    /** Record of a patient whose treatment began at startTime. Waiting time = start - arrival. */
    static PatientRecord started(Patient patient, int startTime, int stopTime) {
        int finishTime = startTime + patient.getUrgency().getTreatmentMinutes();
        TreatmentStatus status = finishTime <= stopTime ? TreatmentStatus.TREATED : TreatmentStatus.IN_TREATMENT;
        return new PatientRecord(patient, status, startTime, finishTime, startTime - patient.getArrivalTime());
    }

    /** Record of a patient whom no doctor had seen when the simulation stopped. */
    static PatientRecord notStarted(Patient patient, int stopTime) {
        if (patient.getArrivalTime() > stopTime) {
            return new PatientRecord(patient, TreatmentStatus.NOT_ARRIVED, NOT_STARTED, NOT_STARTED, 0);
        }
        return new PatientRecord(patient, TreatmentStatus.WAITING, NOT_STARTED, NOT_STARTED,
                stopTime - patient.getArrivalTime());
    }

    public int getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public TreatmentStatus getStatus() {
        return status;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }
}
