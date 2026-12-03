/**
 * Custom UNCHECKED exception thrown when student registration or mark data is invalid.
 */
public class InvalidStudentDataException extends RuntimeException {
    public InvalidStudentDataException(String message) {
        super(message);
    }
}
