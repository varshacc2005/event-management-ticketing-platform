package com.varsha.eventmanagementticketingplatform.checkin.entity;

import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "volunteer_assignments",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_event_volunteer",
           columnNames = {"event_id", "volunteer_id"}))
public class VolunteerAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private User volunteer;

    private LocalDateTime assignedAt;

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public User getVolunteer() { return volunteer; }
    public void setVolunteer(User volunteer) { this.volunteer = volunteer; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
