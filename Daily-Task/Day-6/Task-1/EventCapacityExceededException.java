/**
 * Custom CHECKED exception (extends Exception) thrown when requested seats exceed capacity.
 */
public class EventCapacityExceededException extends Exception {
    private final int requestedSeats;
    private final int remainingSeats;

    public EventCapacityExceededException(int requestedSeats, int remainingSeats) {
        super("Requested " + requestedSeats + " seats, but only " + remainingSeats + " remain.");
        this.requestedSeats = requestedSeats;
        this.remainingSeats = remainingSeats;
    }

    public int getRequestedSeats() {
        return requestedSeats;
    }

    public int getRemainingSeats() {
        return remainingSeats;
    }
}
