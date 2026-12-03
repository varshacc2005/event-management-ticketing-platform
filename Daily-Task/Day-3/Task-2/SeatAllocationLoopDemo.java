/**
 * Day 3 (Task 2) - Control Flow (for, while, enhanced for, break, continue):
 * Simulates processing seat rows and incoming booking requests with
 * reserved-seat skipping (continue) and capacity exhaustion stop (break).
 */
public class SeatAllocationLoopDemo {

    public static void main(String[] args) {
        System.out.println("=== Day 3 / Task 2: Seat Allocation Loop Processor ===");

        // Seat codes: "OPEN", "MAINT" (under maintenance), "VIP_HOLD" (reserved)
        String[] auditoriumSeats = {
                "OPEN", "VIP_HOLD", "OPEN", "MAINT", "OPEN", "OPEN", "VIP_HOLD", "OPEN"
        };

        // Incoming booking requests (attendee names)
        String[] bookingRequests = {"Aarav", "Diya", "Rohan", "Sneha", "Vikram", "Ananya"};
        String[] confirmedAssignees = new String[auditoriumSeats.length];

        int seatCursor = 0;
        int requestCursor = 0;
        int bookedCount = 0;

        // 1. while loop processes incoming queue while requests and seats remain
        while (requestCursor < bookingRequests.length && seatCursor < auditoriumSeats.length) {
            String seatStatus = auditoriumSeats[seatCursor];

            // Skip maintenance or VIP-held seats using continue
            if ("MAINT".equals(seatStatus) || "VIP_HOLD".equals(seatStatus)) {
                System.out.println("Skipping Seat #" + (seatCursor + 1) + " (" + seatStatus + ")");
                seatCursor++;
                continue;
            }

            // Assign open seat to current attendee
            String attendee = bookingRequests[requestCursor];
            confirmedAssignees[seatCursor] = attendee;
            System.out.println("Assigned Seat #" + (seatCursor + 1) + " -> " + attendee);

            bookedCount++;
            seatCursor++;
            requestCursor++;

            // Stop early once maximum batch limit (4 allocations) is reached using break
            if (bookedCount == 4) {
                System.out.println("Batch allocation cap (4 seats) reached. Stopping loop with break.");
                break;
            }
        }

        // 2. Classic for loop to inspect remaining unallocated seats
        int remainingOpen = 0;
        for (int i = 0; i < auditoriumSeats.length; i++) {
            if ("OPEN".equals(auditoriumSeats[i]) && confirmedAssignees[i] == null) {
                remainingOpen++;
            }
        }

        // 3. Enhanced for-each loop to print confirmed manifest
        System.out.println("\n--- Confirmed Seat Manifest ---");
        int displayIndex = 1;
        for (String assignee : confirmedAssignees) {
            if (assignee != null) {
                System.out.println("Seat #" + displayIndex + ": " + assignee);
            }
            displayIndex++;
        }
        System.out.println("Total Confirmed: " + bookedCount + " | Remaining Open Seats: " + remainingOpen);
    }
}
