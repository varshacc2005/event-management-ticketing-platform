/**
 * EventFlow - Waitlist & FIFO Queue Engine
 * Directly models Java Queue<WaitlistEntry> and Day 4 auto-promotion mechanics.
 */

class WaitlistEngine {
  /**
   * Enqueue an attendee into the FIFO waitlist
   */
  static enqueue({ eventId, tierId, attendee }) {
    const data = DataStore.get();
    const event = data.events.find(e => e.eventId === eventId);
    const tier = data.ticketTiers.find(t => t.tierId === tierId);

    if (!event || !tier) throw new Error('Event or tier invalid.');

    // Check if attendee is already on waitlist for this tier
    const alreadyWaiting = data.waitlist.some(
      w => w.eventId === eventId && w.tierId === tierId && w.attendeeId === attendee.userId && w.status === 'WAITING'
    );

    if (alreadyWaiting) {
      throw new Error('You are already on the waitlist for this tier.');
    }

    // Determine current FIFO queue position
    const currentQueueLength = data.waitlist.filter(
      w => w.eventId === eventId && w.tierId === tierId && w.status === 'WAITING'
    ).length;

    const waitlistId = 'WTL-' + Math.floor(700 + Math.random() * 900);
    const entry = {
      waitlistId: waitlistId,
      eventId: event.eventId,
      tierId: tier.tierId,
      tierName: tier.tierName,
      eventTitle: event.title,
      attendeeId: attendee.userId,
      attendeeName: attendee.name,
      attendeeEmail: attendee.email,
      queuePosition: currentQueueLength + 1,
      createdAt: new Date().toISOString(),
      status: 'WAITING'
    };

    data.waitlist.push(entry);
    DataStore.save(data);
    return entry;
  }

  /**
   * Automatically poll the FIFO queue and issue a ticket to the next attendee in line
   */
  static checkAndPromoteNext(eventId, tierId) {
    const data = DataStore.get();
    
    // Find earliest waiting attendee (FIFO)
    const queue = data.waitlist
      .filter(w => w.eventId === eventId && w.tierId === tierId && w.status === 'WAITING')
      .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));

    if (queue.length === 0) {
      return null; // No one waiting
    }

    const nextInLine = queue[0];
    const tier = data.ticketTiers.find(t => t.tierId === tierId);
    const event = data.events.find(e => e.eventId === eventId);
    const venue = data.venues.find(v => v.venueId === event?.venueId);

    if (!tier || !event) return null;

    // Mark waitlist entry as PROMOTED
    nextInLine.status = 'PROMOTED';
    nextInLine.promotedAt = new Date().toISOString();

    // Re-increment booked count
    tier.bookedCount += 1;

    // Create automatic registration & ticket
    const regId = 'REG-AUTO-' + Math.floor(1000 + Math.random() * 9000);
    const registration = {
      registrationId: regId,
      eventId: event.eventId,
      attendeeId: nextInLine.attendeeId,
      tierId: tier.tierId,
      ticketCount: 1,
      totalAmount: tier.price,
      status: 'CONFIRMED',
      paymentMethod: 'Auto-Promoted (Waitlist)',
      createdAt: new Date().toISOString()
    };
    data.registrations.unshift(registration);

    const ticketId = 'TKT-2026-WL-' + Math.floor(100 + Math.random() * 900);
    const newTicket = {
      ticketId: ticketId,
      registrationId: regId,
      eventId: event.eventId,
      tierId: tier.tierId,
      attendeeId: nextInLine.attendeeId,
      attendeeName: nextInLine.attendeeName,
      attendeeEmail: nextInLine.attendeeEmail,
      tierName: tier.tierName,
      eventTitle: event.title,
      venueName: venue ? venue.name : 'Main Arena',
      eventDate: event.eventDate,
      price: tier.price,
      qrToken: `QR-WAITLIST-PROMOTED-${ticketId}`,
      status: 'ACTIVE',
      checkedIn: false
    };
    data.tickets.unshift(newTicket);

    // Update positions of remaining waiting candidates
    let remainingPosition = 1;
    data.waitlist
      .filter(w => w.eventId === eventId && w.tierId === tierId && w.status === 'WAITING')
      .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
      .forEach(entry => {
        entry.queuePosition = remainingPosition++;
      });

    DataStore.save(data);

    return {
      promotedEntry: nextInLine,
      issuedTicket: newTicket
    };
  }

  /**
   * Get waitlist entries for a specific attendee
   */
  static getAttendeeWaitlist(attendeeId) {
    const data = DataStore.get();
    return data.waitlist.filter(w => w.attendeeId === attendeeId);
  }
}
