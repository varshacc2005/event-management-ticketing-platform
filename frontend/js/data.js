/**
 * EventFlow - In-Memory & LocalStorage Data Store
 * Initialized with ground-truth relational data from Assessment 2 (seed.sql)
 */

const SEED_DATA = {
  users: [
    {
      userId: 'USR-1001',
      name: 'Alexander Wright',
      email: 'alex.wright@admin.eventflow.com',
      role: 'ADMIN',
      department: 'System Operations',
      city: 'Bengaluru',
      avatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1005',
      name: 'Elena Rostova',
      email: 'elena.rostova@techsummit.org',
      role: 'ORGANISER',
      organizationName: 'Global Tech Summit Inc',
      city: 'Hyderabad',
      avatar: 'https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1004',
      name: 'David Miller',
      email: 'david.miller@soundwave.io',
      role: 'ORGANISER',
      organizationName: 'SoundWave Live Events',
      city: 'Mumbai',
      avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1010',
      name: 'Aarav Sharma',
      email: 'aarav.sharma@gmail.com',
      role: 'ATTENDEE',
      city: 'Bengaluru',
      avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1011',
      name: 'Bhavna Menon',
      email: 'bhavna.menon@outlook.com',
      role: 'ATTENDEE',
      city: 'Chennai',
      avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1025',
      name: 'Pooja Hegde',
      email: 'pooja.hegde@volunteers.org',
      role: 'VOLUNTEER',
      assignedArea: 'Gate A - VIP Desk',
      city: 'Bengaluru',
      avatar: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150&auto=format&fit=crop&q=80'
    },
    {
      userId: 'USR-1026',
      name: 'Rahul Dravid',
      email: 'rahul.dravid@volunteers.org',
      role: 'VOLUNTEER',
      assignedArea: 'Gate B - General Entry',
      city: 'Bengaluru',
      avatar: 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150&auto=format&fit=crop&q=80'
    }
  ],

  venues: [
    {
      venueId: 'VEN-101',
      name: 'Bengaluru International Exhibition Centre (BIEC)',
      city: 'Bengaluru',
      address: '10th Mile, Tumkur Road, Madavara',
      capacity: 5000
    },
    {
      venueId: 'VEN-115',
      name: 'Jawaharlal Nehru Stadium Arena',
      city: 'Delhi',
      address: 'Pragati Vihar, Lodhi Road',
      capacity: 12000
    },
    {
      venueId: 'VEN-109',
      name: 'TechPark Innovation Auditorium',
      city: 'Pune',
      address: 'Rajiv Gandhi Infotech Park, Hinjawadi',
      capacity: 350
    },
    {
      venueId: 'VEN-103',
      name: 'Hyderabad International Convention Centre (HICC)',
      city: 'Hyderabad',
      address: 'Novotel Hotel Complex, Madhapur',
      capacity: 3500
    },
    {
      venueId: 'VEN-118',
      name: 'Chowdiah Memorial Hall',
      city: 'Bengaluru',
      address: '16th Cross, Gayathri Devi Park Ext',
      capacity: 1000
    },
    {
      venueId: 'VEN-119',
      name: 'Shanmukhananda Hall',
      city: 'Mumbai',
      address: 'Flank Road, Sion East',
      capacity: 2700
    }
  ],

  events: [
    {
      eventId: 'EVT-201',
      title: 'Cloud Native & DevOps Summit 2026',
      description: 'Premier enterprise conference on Kubernetes, microservices and CI/CD automation. Features hands-on keynotes and multi-track architecture reviews.',
      category: 'CONFERENCE',
      eventDate: '2026-11-15T09:00:00',
      venueId: 'VEN-101',
      organizerId: 'USR-1005',
      organizerName: 'Global Tech Summit Inc',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800&auto=format&fit=crop&q=80',
      keynoteSpeakers: ['Kelsey Hightower', 'Brendan Burns', 'Elena Rostova'],
      tracks: ['Kubernetes Orchestration', 'eBPF Observability', 'FinOps & Cloud Cost'],
      lunchIncluded: true
    },
    {
      eventId: 'EVT-202',
      title: 'Electric Rhythms Music Festival',
      description: 'Open air electronic music experience with international synth artists, mesmerizing visual lasers, and curated food trucks.',
      category: 'CONCERT',
      eventDate: '2026-11-20T18:00:00',
      venueId: 'VEN-115',
      organizerId: 'USR-1004',
      organizerName: 'SoundWave Live Events',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=800&auto=format&fit=crop&q=80',
      headlinerArtist: 'Armin Van Buuren & KSHMR',
      backstageAccessAvailable: true,
      soundSystem: 'L-Acoustics K1 Line Array'
    },
    {
      eventId: 'EVT-203',
      title: 'Practical Microservices in Java Workshop',
      description: 'Deep dive code lab on Spring Boot 3.3, gRPC, Docker containerization, and distributed tracing with OpenTelemetry.',
      category: 'WORKSHOP',
      eventDate: '2026-11-25T10:00:00',
      venueId: 'VEN-109',
      organizerId: 'USR-1005',
      organizerName: 'Global Tech Summit Inc',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&auto=format&fit=crop&q=80',
      instructor: 'Venkat Subramaniam',
      prerequisites: 'Core Java, Basic Git knowledge',
      laptopRequired: true
    },
    {
      eventId: 'EVT-204',
      title: 'Generative AI & LLM Systems Seminar',
      description: 'Executive keynote and panel discussions on enterprise LLM deployment, RAG pipelines, fine-tuning, and AI governance.',
      category: 'SEMINAR',
      eventDate: '2026-11-28T14:00:00',
      venueId: 'VEN-103',
      organizerId: 'USR-1005',
      organizerName: 'Global Tech Summit Inc',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1677442136019-21780efad99a?w=800&auto=format&fit=crop&q=80',
      keynoteSpeakers: ['Dr. Andrew Ng', 'Yann LeCun (Virtual)'],
      tracks: ['Model Serving', 'Agentic Workflows', 'AI Security'],
      lunchIncluded: false
    },
    {
      eventId: 'EVT-205',
      title: 'Acoustic Unplugged Night Bangalore',
      description: 'Intimate live concert featuring celebrated indie-folk performers, candlelight ambiance, and acoustic strings.',
      category: 'CONCERT',
      eventDate: '2026-12-05T19:00:00',
      venueId: 'VEN-118',
      organizerId: 'USR-1004',
      organizerName: 'SoundWave Live Events',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=800&auto=format&fit=crop&q=80',
      headlinerArtist: 'Prateek Kuhad & Anuv Jain',
      backstageAccessAvailable: false,
      soundSystem: 'Bose Professional Acoustic Rig'
    },
    {
      eventId: 'EVT-209',
      title: 'Fusion Jazz Night Live in Mumbai',
      description: 'Electrifying instrumental jazz fusion with saxophone maestros, funk drummers, and brass section.',
      category: 'CONCERT',
      eventDate: '2026-12-28T20:00:00',
      venueId: 'VEN-119',
      organizerId: 'USR-1004',
      organizerName: 'SoundWave Live Events',
      status: 'PUBLISHED',
      banner: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&auto=format&fit=crop&q=80',
      headlinerArtist: 'Louiz Banks & Friends',
      backstageAccessAvailable: true,
      soundSystem: 'Meyer Sound Sound-Design Rig'
    }
  ],

  ticketTiers: [
    {
      tierId: 'TTR-301',
      eventId: 'EVT-201',
      tierName: 'Early Bird Pass',
      price: 1499,
      capacity: 100,
      bookedCount: 100, // Sold out to trigger waitlist!
      perks: ['Access to all keynote stages', 'Delegate Kit', 'Conference Lunch']
    },
    {
      tierId: 'TTR-302',
      eventId: 'EVT-201',
      tierName: 'Standard Delegate',
      price: 2499,
      capacity: 250,
      bookedCount: 180,
      perks: ['Full Conference Access', 'Lunch & Networking Mixer', 'Session Recordings']
    },
    {
      tierId: 'TTR-303',
      eventId: 'EVT-201',
      tierName: 'VIP Executive Pass',
      price: 4999,
      capacity: 50,
      bookedCount: 48,
      perks: ['VIP Reserved Front Rows', 'Exclusive Speakers Lounge Access', 'Private Dinner']
    },

    {
      tierId: 'TTR-304',
      eventId: 'EVT-202',
      tierName: 'General Admission',
      price: 799,
      capacity: 1000,
      bookedCount: 650,
      perks: ['Access to Main Stage Grounds', 'Festival Wristband', 'Food & Beverage Stalls']
    },
    {
      tierId: 'TTR-305',
      eventId: 'EVT-202',
      tierName: 'VIP Pit Pass',
      price: 1999,
      capacity: 200,
      bookedCount: 200, // Sold out to trigger waitlist!
      perks: ['Front of Stage Access', 'Express Queue Entry', '2 Complimentary Drinks']
    },
    {
      tierId: 'TTR-306',
      eventId: 'EVT-202',
      tierName: 'Early Bird GA',
      price: 599,
      capacity: 300,
      bookedCount: 300, // Sold out
      perks: ['Main Stage Access', 'Discounted Entry']
    },

    {
      tierId: 'TTR-307',
      eventId: 'EVT-203',
      tierName: 'Student Pass',
      price: 499,
      capacity: 40,
      bookedCount: 38,
      perks: ['Workshop Lab Access', 'Digital Certificate', 'Starter Repository']
    },
    {
      tierId: 'TTR-308',
      eventId: 'EVT-203',
      tierName: 'Professional Lab Pass',
      price: 1299,
      capacity: 60,
      bookedCount: 45,
      perks: ['Hands-on Sandbox Cluster Access', '1-on-1 Code Review', 'Certificate of Completion']
    },

    {
      tierId: 'TTR-309',
      eventId: 'EVT-204',
      tierName: 'Standard Admission',
      price: 1499,
      capacity: 120,
      bookedCount: 70,
      perks: ['Keynote Sessions', 'Panel Discussions', 'Whitepaper Pack']
    },
    {
      tierId: 'TTR-311',
      eventId: 'EVT-205',
      tierName: 'Balcony Seat',
      price: 650,
      capacity: 150,
      bookedCount: 90,
      perks: ['Balcony View Seating', 'Acoustic Sound Horizon']
    },
    {
      tierId: 'TTR-312',
      eventId: 'EVT-205',
      tierName: 'Front Row Premium',
      price: 1500,
      capacity: 50,
      bookedCount: 50, // Sold out
      perks: ['Closest Acoustic Proximity', 'Signed Souvenir Card']
    },
    {
      tierId: 'TTR-313',
      eventId: 'EVT-209',
      tierName: 'Jazz Club Entry',
      price: 1200,
      capacity: 180,
      bookedCount: 110,
      perks: ['Table Seating', 'Cocktail Voucher']
    }
  ],

  registrations: [
    {
      registrationId: 'REG-9001',
      eventId: 'EVT-201',
      attendeeId: 'USR-1010',
      tierId: 'TTR-302',
      ticketCount: 1,
      totalAmount: 2499,
      status: 'CONFIRMED',
      paymentMethod: 'UPI',
      createdAt: '2026-10-10T14:30:00'
    },
    {
      registrationId: 'REG-9002',
      eventId: 'EVT-202',
      attendeeId: 'USR-1010',
      tierId: 'TTR-304',
      ticketCount: 2,
      totalAmount: 1598,
      status: 'CONFIRMED',
      paymentMethod: 'Credit Card',
      createdAt: '2026-10-12T16:00:00'
    },
    {
      registrationId: 'REG-9003',
      eventId: 'EVT-203',
      attendeeId: 'USR-1011',
      tierId: 'TTR-308',
      ticketCount: 1,
      totalAmount: 1299,
      status: 'CONFIRMED',
      paymentMethod: 'NetBanking',
      createdAt: '2026-10-14T11:20:00'
    }
  ],

  tickets: [
    {
      ticketId: 'TKT-2026-001',
      registrationId: 'REG-9001',
      eventId: 'EVT-201',
      tierId: 'TTR-302',
      attendeeId: 'USR-1010',
      attendeeName: 'Aarav Sharma',
      attendeeEmail: 'aarav.sharma@gmail.com',
      tierName: 'Standard Delegate',
      eventTitle: 'Cloud Native & DevOps Summit 2026',
      venueName: 'Bengaluru International Exhibition Centre (BIEC)',
      eventDate: '2026-11-15T09:00:00',
      price: 2499,
      qrToken: 'QR-EVT201-TTR302-TKT001-VERIFIED',
      status: 'ACTIVE',
      checkedIn: false
    },
    {
      ticketId: 'TKT-2026-002',
      registrationId: 'REG-9002',
      eventId: 'EVT-202',
      tierId: 'TTR-304',
      attendeeId: 'USR-1010',
      attendeeName: 'Aarav Sharma',
      attendeeEmail: 'aarav.sharma@gmail.com',
      tierName: 'General Admission',
      eventTitle: 'Electric Rhythms Music Festival',
      venueName: 'Jawaharlal Nehru Stadium Arena',
      eventDate: '2026-11-20T18:00:00',
      price: 799,
      qrToken: 'QR-EVT202-TTR304-TKT002-VERIFIED',
      status: 'ACTIVE',
      checkedIn: true,
      checkInTime: '2026-11-20T17:45:00',
      checkedInBy: 'USR-1025'
    },
    {
      ticketId: 'TKT-2026-003',
      registrationId: 'REG-9003',
      eventId: 'EVT-203',
      tierId: 'TTR-308',
      attendeeId: 'USR-1011',
      attendeeName: 'Bhavna Menon',
      attendeeEmail: 'bhavna.menon@outlook.com',
      tierName: 'Professional Lab Pass',
      eventTitle: 'Practical Microservices in Java Workshop',
      venueName: 'TechPark Innovation Auditorium',
      eventDate: '2026-11-25T10:00:00',
      price: 1299,
      qrToken: 'QR-EVT203-TTR308-TKT003-VERIFIED',
      status: 'ACTIVE',
      checkedIn: false
    }
  ],

  waitlist: [
    {
      waitlistId: 'WTL-701',
      eventId: 'EVT-201',
      tierId: 'TTR-301', // Early bird sold out
      tierName: 'Early Bird Pass',
      eventTitle: 'Cloud Native & DevOps Summit 2026',
      attendeeId: 'USR-1011',
      attendeeName: 'Bhavna Menon',
      attendeeEmail: 'bhavna.menon@outlook.com',
      queuePosition: 1,
      createdAt: '2026-10-15T09:15:00',
      status: 'WAITING'
    },
    {
      waitlistId: 'WTL-702',
      eventId: 'EVT-202',
      tierId: 'TTR-305', // VIP Pit Pass sold out
      tierName: 'VIP Pit Pass',
      eventTitle: 'Electric Rhythms Music Festival',
      attendeeId: 'USR-1010',
      attendeeName: 'Aarav Sharma',
      attendeeEmail: 'aarav.sharma@gmail.com',
      queuePosition: 1,
      createdAt: '2026-10-15T11:40:00',
      status: 'WAITING'
    }
  ],

  checkins: [
    {
      checkinId: 'CHK-801',
      ticketId: 'TKT-2026-002',
      volunteerId: 'USR-1025',
      volunteerName: 'Pooja Hegde',
      gate: 'Gate A - VIP Desk',
      checkinTime: '2026-11-20T17:45:00',
      status: 'SUCCESS'
    }
  ],

  reviews: [
    {
      reviewId: 'REV-501',
      eventId: 'EVT-201',
      attendeeId: 'USR-1010',
      attendeeName: 'Aarav Sharma',
      rating: 5,
      comment: 'Fantastic summit! The Kubernetes deep dives and architecture diagrams were top-notch.',
      date: '2026-10-14'
    },
    {
      reviewId: 'REV-502',
      eventId: 'EVT-202',
      attendeeId: 'USR-1011',
      attendeeName: 'Bhavna Menon',
      rating: 5,
      comment: 'Unreal energy and sound quality. Best concert of the year!',
      date: '2026-10-15'
    }
  ]
};

// Storage Key
const STORAGE_KEY = 'EVENTFLOW_DATA_STORE_V1';

/**
 * Storage Manager for Persistent App State
 */
class DataStore {
  static init() {
    const existing = localStorage.getItem(STORAGE_KEY);
    if (!existing) {
      this.reset();
    }
  }

  static get() {
    try {
      const data = localStorage.getItem(STORAGE_KEY);
      return data ? JSON.parse(data) : JSON.parse(JSON.stringify(SEED_DATA));
    } catch (e) {
      console.error('Failed to parse localStorage, resetting to seed data', e);
      return JSON.parse(JSON.stringify(SEED_DATA));
    }
  }

  static save(data) {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
      window.dispatchEvent(new CustomEvent('eventflow:datachanged', { detail: data }));
    } catch (e) {
      console.error('Failed to save to localStorage', e);
    }
  }

  static reset() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(SEED_DATA));
    window.dispatchEvent(new CustomEvent('eventflow:datachanged', { detail: SEED_DATA }));
    return SEED_DATA;
  }
}

// Auto-initialize on script load
DataStore.init();
