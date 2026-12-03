package com.training.day4.model;

/**
 * Demonstrates strict encapsulation: private state mutated only through validated methods.
 */
public class VenueHall {
    private final String hallName;
    private final int totalCapacity;
    private int bookedSeats;

    public VenueHall(String hallName, int totalCapacity) {
        if (hallName == null || hallName.isBlank()) {
            throw new IllegalArgumentException("Hall name cannot be blank.");
        }
        if (totalCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        this.hallName = hallName.trim();
        this.totalCapacity = totalCapacity;
        this.bookedSeats = 0;
    }

    public String getHallName() {
        return hallName;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    public int getAvailableSeats() {
        return totalCapacity - bookedSeats;
    }

    public boolean reserveSeats(int count) {
        if (count <= 0) {
            System.out.println("[ENCAPSULATION GUARD] Seat count must be positive: " + count);
            return false;
        }
        if (bookedSeats + count > totalCapacity) {
            System.out.println("[ENCAPSULATION GUARD] Cannot book " + count
                    + " seats; only " + getAvailableSeats() + " remaining.");
            return false;
        }
        this.bookedSeats += count;
        return true;
    }

    // Package-private helper visible only inside com.training.day4.model
    String internalStatusSummary() {
        return bookedSeats + "/" + totalCapacity + " booked";
    }
}
