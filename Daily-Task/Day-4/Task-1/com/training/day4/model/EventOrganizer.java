package com.training.day4.model;

/**
 * Subclass demonstrating 'super(...)' constructor chaining, 'this(...)' constructor
 * overloading, access to 'protected' fields, and encapsulation.
 */
public class EventOrganizer extends Person {
    private String organizationName;
    private int eventsHosted;

    // Overloaded constructor delegating via this(...)
    public EventOrganizer(String internalId, String fullName, String email) {
        this(internalId, fullName, email, "Independent Organizer");
    }

    // Primary constructor chaining to superclass via super(...)
    public EventOrganizer(String internalId, String fullName, String email, String organizationName) {
        super(internalId, fullName, email);
        this.auditTag = "ORGANIZER"; // Allowed because both are in com.training.day4.model
        setOrganizationName(organizationName);
        this.eventsHosted = 0;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public final void setOrganizationName(String organizationName) {
        if (organizationName == null || organizationName.isBlank()) {
            throw new IllegalArgumentException("Organization name cannot be blank.");
        }
        this.organizationName = organizationName.trim();
    }

    public int getEventsHosted() {
        return eventsHosted;
    }

    public void hostNewEvent(VenueHall hall) {
        if (hall == null) {
            throw new IllegalArgumentException("VenueHall cannot be null.");
        }
        this.eventsHosted++;
        System.out.println(this.fullName + " (" + organizationName + ") scheduled an event at "
                + hall.getHallName() + " [" + hall.internalStatusSummary() + "]");
    }

    @Override
    public String describeRole() {
        return super.describeRole() + " | Org: " + organizationName + " | Hosted: " + eventsHosted;
    }
}
