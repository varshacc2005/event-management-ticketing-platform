/**
 * Day 6 - Exception Handling:
 * Demonstrates try/catch/finally, throw/throws, custom checked exceptions,
 * and custom unchecked exceptions across realistic ticket booking failures.
 */
public class ExceptionHandlingApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("         DAY 6: EXCEPTION HANDLING SCENARIOS        ");
        System.out.println("====================================================");

        TicketBookingProcessor processor = new TicketBookingProcessor(5, 1000.0);

        runAttempt(processor, "Aarav Sharma", 2, 3000.0);   // Success
        runAttempt(processor, "Diya Patel", 0, 2000.0);     // Unchecked: InvalidTicketInputException
        runAttempt(processor, "Rohan Verma", 2, 1200.0);    // Checked: InsufficientBalanceException
        runAttempt(processor, "Sneha Iyer", 4, 10000.0);    // Checked: EventCapacityExceededException
        runAttempt(processor, "Ananya Gupta", 3, 5000.0);   // Success (uses remaining 3 seats)
    }

    private static void runAttempt(TicketBookingProcessor processor,
                                   String attendee, int qty, double wallet) {
        System.out.println("\n[Attempt] Attendee=" + attendee + ", Qty=" + qty + ", Wallet=INR " + wallet);
        try {
            String confirmation = processor.processBooking(attendee, qty, wallet);
            System.out.println("  [OK] " + confirmation);
        } catch (EventCapacityExceededException e) {
            System.out.println("  [CHECKED CAPACITY ERROR] " + e.getMessage()
                    + " (Suggested max qty: " + e.getRemainingSeats() + ")");
        } catch (InsufficientBalanceException e) {
            double shortfall = e.getRequiredAmount() - e.getAvailableBalance();
            System.out.printf("  [CHECKED PAYMENT ERROR] %s (Shortfall: INR %.2f)%n",
                    e.getMessage(), shortfall);
        } catch (InvalidTicketInputException e) {
            System.out.println("  [UNCHECKED INPUT ERROR] " + e.getMessage());
        } finally {
            System.out.println("  [FINALLY AUDIT] Current inventory snapshot: "
                    + processor.getAvailableSeats() + " seat(s) left.");
        }
    }
}
