/**
 * EventFlow - Booking & Ticketing Engine
 * Implements Bookable interface rules:
 * - Ticket limit: Max 4 tickets per attendee per event
 * - Capacity validation & EventSoldOutException handling
 * - Atomic registration and unique QR ticket generation
 * - Ticket cancellation with automatic waitlist queue promotion trigger
 */

class BookingEngine {
  /**
   * Calculate already booked tickets by attendee for specific event
   */
  static getAttendeeTicketCount(attendeeId, eventId) {
    const data = DataStore.get();
    return data.tickets.filter(
      t => t.attendeeId === attendeeId && t.eventId === eventId && t.status === 'ACTIVE'
    ).length;
  }

  /**
   * Book tickets with business validations
   */
  static bookTicket({ eventId, tierId, quantity = 1, attendee, paymentMethod = 'UPI' }) {
    const data = DataStore.get();
    const event = data.events.find(e => e.eventId === eventId);
    const tier = data.ticketTiers.find(t => t.tierId === tierId);

    if (!event) throw new Error('Event not found.');
    if (!tier) throw new Error('Selected ticket tier not found.');

    // 1. Capacity Check -> If sold out, raise EventSoldOutException
    const remainingSeats = tier.capacity - tier.bookedCount;
    if (remainingSeats < quantity) {
      const err = new Error(`EventSoldOutException: Not enough seats available in ${tier.tierName}. Available: ${Math.max(0, remainingSeats)}`);
      err.isSoldOut = true;
      err.tierId = tier.tierId;
      err.eventId = event.eventId;
      throw err;
    }

    // 2. 4-Ticket Limit Per Attendee Check
    const currentAttendeeTickets = this.getAttendeeTicketCount(attendee.userId, eventId);
    if (currentAttendeeTickets + quantity > 4) {
      throw new Error(`InvalidBookingException: Limit exceeded. Maximum 4 tickets allowed per attendee for this event (You already hold ${currentAttendeeTickets}).`);
    }

    // 3. Atomic Allocation
    tier.bookedCount += quantity;

    const regId = 'REG-' + Math.floor(1000 + Math.random() * 9000);
    const registration = {
      registrationId: regId,
      eventId: event.eventId,
      attendeeId: attendee.userId,
      tierId: tier.tierId,
      ticketCount: quantity,
      totalAmount: tier.price * quantity,
      status: 'CONFIRMED',
      paymentMethod: paymentMethod,
      createdAt: new Date().toISOString()
    };
    data.registrations.unshift(registration);

    const generatedTickets = [];
    const venue = data.venues.find(v => v.venueId === event.venueId);

    for (let i = 0; i < quantity; i++) {
      const ticketId = 'TKT-2026-' + Math.floor(100 + Math.random() * 900) + '-' + (i + 1);
      const qrToken = `QR-${event.eventId}-${tier.tierId}-${ticketId}-${Date.now()}`;
      
      const newTicket = {
        ticketId: ticketId,
        registrationId: regId,
        eventId: event.eventId,
        tierId: tier.tierId,
        attendeeId: attendee.userId,
        attendeeName: attendee.name,
        attendeeEmail: attendee.email,
        tierName: tier.tierName,
        eventTitle: event.title,
        venueName: venue ? venue.name : 'Main Arena',
        eventDate: event.eventDate,
        price: tier.price,
        qrToken: qrToken,
        status: 'ACTIVE',
        checkedIn: false
      };
      data.tickets.unshift(newTicket);
      generatedTickets.push(newTicket);
    }

    DataStore.save(data);
    return {
      registration,
      tickets: generatedTickets
    };
  }

  /**
   * Cancel an existing ticket and trigger Waitlist Auto-Promotion
   */
  static cancelTicket(ticketId) {
    const data = DataStore.get();
    const ticketIndex = data.tickets.findIndex(t => t.ticketId === ticketId);

    if (ticketIndex === -1) {
      throw new Error('BookingNotFoundException: Ticket ID not found.');
    }

    const ticket = data.tickets[ticketIndex];
    if (ticket.status === 'CANCELLED') {
      throw new Error('Ticket is already cancelled.');
    }
    if (ticket.checkedIn) {
      throw new Error('Cannot cancel ticket that has already been checked in at the gate.');
    }

    // Mark as cancelled
    ticket.status = 'CANCELLED';
    ticket.cancelledAt = new Date().toISOString();

    // Find Tier to decrement booked count
    const tier = data.ticketTiers.find(t => t.tierId === ticket.tierId);
    if (tier && tier.bookedCount > 0) {
      tier.bookedCount -= 1;
    }

    DataStore.save(data);

    // Trigger Waitlist Auto-Promotion check
    const promotionResult = WaitlistEngine.checkAndPromoteNext(ticket.eventId, ticket.tierId);

    return {
      cancelledTicket: ticket,
      promotedEntry: promotionResult
    };
  }

  /**
   * Get all tickets for a specific attendee
   */
  static getAttendeeTickets(attendeeId) {
    const data = DataStore.get();
    return data.tickets.filter(t => t.attendeeId === attendeeId);
  }
}
