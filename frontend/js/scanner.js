/**
 * EventFlow - Gate Scanner & Ticket Validation Service
 * Reflects Volunteer Check-in portal from Day 8-10 database schema & Day 6 auth roles
 */

class GateScanner {
  /**
   * Validate and check-in a ticket
   */
  static validateAndCheckIn(ticketCodeOrToken, volunteerUser, gate = 'Main Entrance') {
    const data = DataStore.get();
    const query = ticketCodeOrToken.trim();

    // Find ticket by ticketId OR qrToken
    const ticket = data.tickets.find(
      t => t.ticketId.toUpperCase() === query.toUpperCase() || t.qrToken === query
    );

    if (!ticket) {
      return {
        success: false,
        code: 'INVALID_TICKET',
        message: 'Invalid Ticket! No ticket found matching this code.',
        ticket: null
      };
    }

    if (ticket.status === 'CANCELLED') {
      return {
        success: false,
        code: 'TICKET_CANCELLED',
        message: 'Access Denied: This ticket was cancelled by the attendee.',
        ticket
      };
    }

    if (ticket.checkedIn) {
      return {
        success: false,
        code: 'DUPLICATE_CHECKIN',
        message: `Duplicate Warning: Ticket already scanned on ${new Date(ticket.checkInTime).toLocaleTimeString()} by ${ticket.checkedInBy || 'Gate Staff'}!`,
        ticket
      };
    }

    // Process valid check-in
    const checkinTime = new Date().toISOString();
    ticket.checkedIn = true;
    ticket.checkInTime = checkinTime;
    ticket.checkedInBy = volunteerUser.name;

    const checkinRecord = {
      checkinId: 'CHK-' + Math.floor(800 + Math.random() * 900),
      ticketId: ticket.ticketId,
      volunteerId: volunteerUser.userId,
      volunteerName: volunteerUser.name,
      gate: gate,
      checkinTime: checkinTime,
      status: 'SUCCESS'
    };

    data.checkins.unshift(checkinRecord);
    DataStore.save(data);

    return {
      success: true,
      code: 'VALID_ENTRY',
      message: `Verified! Welcome ${ticket.attendeeName} (${ticket.tierName}).`,
      ticket,
      checkinRecord
    };
  }

  /**
   * Get Gate Turnout Statistics
   */
  static getGateStats() {
    const data = DataStore.get();
    const activeTickets = data.tickets.filter(t => t.status === 'ACTIVE');
    const checkedInTickets = activeTickets.filter(t => t.checkedIn);
    
    return {
      totalIssued: activeTickets.length,
      totalCheckedIn: checkedInTickets.length,
      remainingArrivals: activeTickets.length - checkedInTickets.length,
      turnoutRate: activeTickets.length > 0 ? Math.round((checkedInTickets.length / activeTickets.length) * 100) : 0,
      recentCheckins: data.checkins.slice(0, 10)
    };
  }
}
