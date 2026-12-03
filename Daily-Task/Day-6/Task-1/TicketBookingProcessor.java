/**
 * Processes ticket orders while enforcing validation and checked domain exceptions.
 */
public class TicketBookingProcessor {
    private int availableSeats;
    private final double ticketPrice;

    public TicketBookingProcessor(int availableSeats, double ticketPrice) {
        if (availableSeats < 0 || ticketPrice <= 0) {
            throw new InvalidTicketInputException("Initial seats and ticket price must be positive.");
        }
        this.availableSeats = availableSeats;
        this.ticketPrice = ticketPrice;
    }

    /**
     * Books seats if inputs, seat capacity, and wallet balance are valid.
     *
     * @throws EventCapacityExceededException when requested seats exceed available capacity
     * @throws InsufficientBalanceException   when wallet balance cannot cover order total
     */
    public String processBooking(String attendeeName, int quantity, double walletBalance)
            throws EventCapacityExceededException, InsufficientBalanceException {

        if (attendeeName == null || attendeeName.isBlank()) {
            throw new InvalidTicketInputException("Attendee name cannot be blank.");
        }
        if (quantity <= 0 || quantity > 4) {
            throw new InvalidTicketInputException("Quantity must be between 1 and 4 (received: " + quantity + ").");
        }
        if (quantity > availableSeats) {
            throw new EventCapacityExceededException(quantity, availableSeats);
        }

        double totalCost = quantity * ticketPrice;
        if (walletBalance < totalCost) {
            throw new InsufficientBalanceException(totalCost, walletBalance);
        }

        availableSeats -= quantity;
        return String.format("Confirmed %d ticket(s) for %s | Paid: INR %.2f | Remaining seats: %d",
                quantity, attendeeName, totalCost, availableSeats);
    }

    public int getAvailableSeats() {
        return availableSeats;
    }
}
