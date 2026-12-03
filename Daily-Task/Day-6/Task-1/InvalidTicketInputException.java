/**
 * Custom UNCHECKED exception (extends RuntimeException) for invalid caller arguments.
 */
public class InvalidTicketInputException extends RuntimeException {
    public InvalidTicketInputException(String message) {
        super(message);
    }
}
