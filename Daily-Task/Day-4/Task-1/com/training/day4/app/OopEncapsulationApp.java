package com.training.day4.app;

import com.training.day4.model.EventOrganizer;
import com.training.day4.model.VenueHall;

/**
 * Day 4 - OOP Concepts:
 * Demonstrates classes/objects, constructors (this & super), packages,
 * access modifiers across package boundaries, and encapsulation.
 */
public class OopEncapsulationApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   DAY 4: OOP, ENCAPSULATION, THIS/SUPER & PACKAGES ");
        System.out.println("====================================================");

        VenueHall mainAuditorium = new VenueHall("Grand Tech Auditorium", 100);

        // Constructor chaining: 3-arg constructor delegates via this(...) to 4-arg constructor -> super(...)
        EventOrganizer independentOrg = new EventOrganizer(
                "ORG-01", "Rohan Verma", "rohan@events.in");
        EventOrganizer corporateOrg = new EventOrganizer(
                "ORG-02", "Elena Rostova", "elena@cloudsummit.io", "CloudSummit Global");

        independentOrg.hostNewEvent(mainAuditorium);
        corporateOrg.hostNewEvent(mainAuditorium);

        System.out.println("\n--- Encapsulation & Seat Reservation Guards ---");
        System.out.println("Book 40 seats -> " + mainAuditorium.reserveSeats(40));
        System.out.println("Book -5 seats -> " + mainAuditorium.reserveSeats(-5));
        System.out.println("Book 80 seats -> " + mainAuditorium.reserveSeats(80));
        System.out.println("Available seats remaining: " + mainAuditorium.getAvailableSeats());

        System.out.println("\n--- Cross-Package Public Access Summary ---");
        System.out.println(independentOrg.describeRole());
        System.out.println(corporateOrg.describeRole());

        // Note: Attempting mainAuditorium.bookedSeats = -10 or independentOrg.auditTag
        // from com.training.day4.app fails at compile time due to private / package-private modifiers.
    }
}
