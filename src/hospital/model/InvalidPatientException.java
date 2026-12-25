package hospital.model;

/** Thrown when patient data breaks a validation rule. The message is safe to show to the user. */
public class InvalidPatientException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidPatientException(String message) {
        super(message);
    }
}
