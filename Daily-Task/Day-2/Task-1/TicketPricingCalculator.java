/**
 * Day 2 - Language Fundamentals:
 * Practical event ticket pricing & seat inventory calculator demonstrating
 * all 8 primitive data types, final constants, 1D/2D arrays, operators,
 * widening/narrowing type casting, and overflow safety.
 */
public class TicketPricingCalculator {

    // Constants (immutable values using final)
    private static final int MAX_TICKETS_PER_ORDER = 4;
    private static final double GST_RATE = 0.18;
    private static final String CURRENCY = "INR";

    // Bitmask flags for ticket perks (bitwise operator demonstration)
    private static final int PERK_LOUNGE = 1;      // 001
    private static final int PERK_BACKSTAGE = 2;   // 010
    private static final int PERK_PARKING = 4;     // 100

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("        DAY 2: JAVA LANGUAGE FUNDAMENTALS           ");
        System.out.println("====================================================");

        // 1. All 8 Primitive Data Types in a realistic ticketing context
        byte hallNumber = 3;                      // 8-bit signed (-128 to 127)
        short totalRows = 12;                     // 16-bit signed
        int requestedSeats = 3;                   // 32-bit signed
        long transactionId = 9876543210123L;      // 64-bit signed (L suffix)
        float earlyBirdDiscountRate = 0.10f;      // 32-bit IEEE 754 (f suffix)
        double baseTicketPrice = 1499.75;         // 64-bit IEEE 754
        char tierGrade = 'V';                     // 16-bit Unicode ('V' = VIP)
        boolean isEarlyBird = true;               // true / false

        System.out.println("Transaction ID : " + transactionId);
        System.out.println("Hall / Rows    : Hall-" + hallNumber + " (" + totalRows + " rows)");
        System.out.println("Tier Grade     : " + tierGrade + " | Early Bird: " + isEarlyBird);

        // 2. 1D Array (tier prices) and 2D Array (venue seat map: 1 = booked, 0 = available)
        double[] tierPrices = {499.00, 999.50, baseTicketPrice}; // General, Standard, VIP
        int[][] seatGrid = {
                {1, 1, 0, 0},
                {1, 0, 0, 1},
                {0, 0, 0, 0}
        };

        int availableCount = 0;
        for (int r = 0; r < seatGrid.length; r++) {
            for (int c = 0; c < seatGrid[r].length; c++) {
                if (seatGrid[r][c] == 0) {
                    availableCount++;
                }
            }
        }
        System.out.println("Tier Prices    : General=" + tierPrices[0]
                + ", Standard=" + tierPrices[1] + ", VIP=" + tierPrices[2]);
        System.out.println("Available Seats in 3x4 Grid: " + availableCount);

        // 3. Operators: Relational, Logical, Arithmetic, Compound, Ternary
        boolean orderAllowed = (requestedSeats > 0)
                && (requestedSeats <= MAX_TICKETS_PER_ORDER)
                && (requestedSeats <= availableCount);

        String eligibilityLabel = orderAllowed ? "APPROVED" : "REJECTED";
        System.out.println("Order Status (" + requestedSeats + " seats): " + eligibilityLabel);

        double subtotal = requestedSeats * baseTicketPrice;
        double discount = isEarlyBird ? subtotal * earlyBirdDiscountRate : 0.0;
        double discountedAmount = subtotal;
        discountedAmount -= discount; // Compound assignment operator

        double tax = discountedAmount * GST_RATE;
        double finalTotal = discountedAmount + tax;

        System.out.printf("Subtotal: %s %.2f | Discount: %.2f | GST (18%%): %.2f | Total: %.2f%n",
                CURRENCY, subtotal, discount, tax, finalTotal);

        // 4. Bitwise operators for perk flags
        int vipPerks = PERK_LOUNGE | PERK_BACKSTAGE | PERK_PARKING; // Combine flags (OR)
        boolean hasBackstage = (vipPerks & PERK_BACKSTAGE) != 0;   // Check flag (AND)
        System.out.println("VIP Perks Bitmask: " + Integer.toBinaryString(vipPerks)
                + " | Includes Backstage: " + hasBackstage);

        // 5. Type Casting: Widening (implicit) vs Narrowing (explicit)
        int seatQuota = 250;
        double widenedQuota = seatQuota; // Implicit widening: int -> double (no precision loss)
        int roundedPayable = (int) Math.round(finalTotal); // Explicit narrowing: double -> int

        System.out.println("\n--- Type Casting & Overflow Guard ---");
        System.out.println("Widening (int -> double): " + seatQuota + " -> " + widenedQuota);
        System.out.println("Narrowing (double -> int rounded): " + finalTotal + " -> " + roundedPayable);

        // Safe narrowing into byte: check bounds before casting to prevent silent overflow
        int candidateValue = 200;
        if (candidateValue >= Byte.MIN_VALUE && candidateValue <= Byte.MAX_VALUE) {
            byte safeByte = (byte) candidateValue;
            System.out.println("Safe byte value: " + safeByte);
        } else {
            System.out.println("Prevented narrowing overflow: " + candidateValue
                    + " exceeds byte range [" + Byte.MIN_VALUE + ".." + Byte.MAX_VALUE + "]");
        }
    }
}
