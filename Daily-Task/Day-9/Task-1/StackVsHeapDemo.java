/**
 * Day 9 (Task 1) - Stack vs Heap Memory & Reference Semantics:
 * Demonstrates how primitive local variables and object references live on stack frames
 * while objects live on the heap, and how Java passes references by value.
 */
public class StackVsHeapDemo {

    static class TicketOrder {
        String eventCode;
        int seats;

        TicketOrder(String eventCode, int seats) {
            this.eventCode = eventCode;
            this.seats = seats;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Day 9 / Task 1: Stack vs Heap Memory ===");

        // Local primitive stored directly in main's stack frame
        int localQuota = 4;
        // Reference variable 'primaryOrder' sits on stack; TicketOrder instance sits on heap
        TicketOrder primaryOrder = new TicketOrder("EVT-101", 2);
        // Alias points to the exact same heap object
        TicketOrder aliasOrder = primaryOrder;

        mutatePrimitiveAndReference(localQuota, primaryOrder);

        System.out.println("After method call:");
        System.out.println("  localQuota (primitive unchanged on caller stack): " + localQuota);
        System.out.println("  primaryOrder.seats (heap mutation visible)      : " + primaryOrder.seats);
        System.out.println("  primaryOrder == aliasOrder (same heap address)  : " + (primaryOrder == aliasOrder));

        TicketOrder separateOrder = new TicketOrder("EVT-101", 3);
        System.out.println("  primaryOrder == separateOrder (distinct objects): " + (primaryOrder == separateOrder));
    }

    private static void mutatePrimitiveAndReference(int quotaCopy, TicketOrder orderRefCopy) {
        // Modifies only this stack frame's copy of the int
        quotaCopy = 99;
        // Mutates the shared heap object pointed to by both references
        orderRefCopy.seats = 3;
        // Reassigning the parameter reference only changes this frame's local reference
        orderRefCopy = new TicketOrder("EVT-999", 10);
        System.out.println("Inside helper frame: quotaCopy=" + quotaCopy
                + ", reassigned orderRefCopy=" + orderRefCopy.eventCode);
    }
}
