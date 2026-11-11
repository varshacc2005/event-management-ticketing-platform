/**
 * EventFlow - Core UI Application Controller
 * Connects Auth, Booking, Waitlist, Scanner, and Analytics
 */

// Global State
let currentTab = 'events';
let activeCategory = 'ALL';
let activeSearchQuery = '';
let selectedEventForBooking = null;
let selectedTierForBooking = null;
let bookingQuantity = 1;

document.addEventListener('DOMContentLoaded', () => {
  initApp();
});

function initApp() {
  updateUserUI();
  setupRoleSwitcher();
  setupCategoryFilters();
  setupSearch();
  setupNavigation();
  renderEventsCatalog();
  renderMyTickets();
  renderOrganizerDashboard();
  renderGateScanner();
  renderAdminDashboard();

  // Listen to Storage and Auth events
  window.addEventListener('eventflow:datachanged', () => {
    refreshAllViews();
  });

  window.addEventListener('eventflow:authchanged', (e) => {
    updateUserUI();
    refreshAllViews();
    showToast(`Switched active profile to ${e.detail.name} (${e.detail.role})`, 'info');
  });
}

function refreshAllViews() {
  renderEventsCatalog();
  renderMyTickets();
  renderOrganizerDashboard();
  renderGateScanner();
  renderAdminDashboard();
}

/**
 * Toast Notification System
 */
function showToast(message, type = 'success') {
  const container = document.getElementById('toastContainer');
  if (!container) return;

  const toast = document.createElement('div');
  const bgClasses = {
    success: 'bg-emerald-600 text-white',
    error: 'bg-rose-600 text-white',
    info: 'bg-indigo-600 text-white',
    warning: 'bg-amber-600 text-white'
  }[type] || 'bg-slate-800 text-white';

  const icons = {
    success: 'fa-check-circle',
    error: 'fa-exclamation-triangle',
    info: 'fa-info-circle',
    warning: 'fa-bell'
  }[type] || 'fa-info-circle';

  toast.className = `flex items-center gap-3 px-5 py-3 rounded-xl shadow-2xl transition-all duration-300 transform translate-y-2 opacity-0 text-sm font-medium ${bgClasses}`;
  toast.innerHTML = `<i class="fa-solid ${icons} text-lg"></i><span>${message}</span>`;

  container.appendChild(toast);

  // Trigger animation
  setTimeout(() => {
    toast.classList.remove('translate-y-2', 'opacity-0');
  }, 10);

  setTimeout(() => {
    toast.classList.add('opacity-0', 'translate-y-2');
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

/**
 * Navigation and Role Switching
 */
function updateUserUI() {
  const user = AuthService.getCurrentUser();
  const userNameElem = document.getElementById('currentUserName');
  const userRoleElem = document.getElementById('currentUserRole');
  const userAvatarElem = document.getElementById('currentUserAvatar');
  const roleBadge = document.getElementById('roleBadge');

  if (userNameElem) userNameElem.textContent = user.name;
  if (userRoleElem) userRoleElem.textContent = user.role;
  if (userAvatarElem) userAvatarElem.src = user.avatar;

  if (roleBadge) {
    const roleColors = {
      ADMIN: 'bg-purple-500/20 text-purple-300 border-purple-500/40',
      ORGANISER: 'bg-indigo-500/20 text-indigo-300 border-indigo-500/40',
      ATTENDEE: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
      VOLUNTEER: 'bg-amber-500/20 text-amber-300 border-amber-500/40'
    };
    roleBadge.className = `px-2 py-0.5 text-xs font-semibold rounded-full border ${roleColors[user.role] || ''}`;
    roleBadge.textContent = user.role;
  }

  // Adjust visible tabs based on role
  document.querySelectorAll('[data-role-tab]').forEach(tab => {
    const requiredRole = tab.getAttribute('data-role-tab');
    if (requiredRole === 'ALL' || requiredRole === user.role) {
      tab.classList.remove('hidden');
    } else {
      tab.classList.add('hidden');
    }
  });
}

function setupRoleSwitcher() {
  const roleSelect = document.getElementById('roleSwitcherSelect');
  if (!roleSelect) return;

  roleSelect.value = AuthService.getCurrentUser().role;
  roleSelect.addEventListener('change', (e) => {
    AuthService.switchRole(e.target.value);
  });
}

function setupNavigation() {
  const navButtons = document.querySelectorAll('[data-tab-target]');
  navButtons.forEach(btn => {
    btn.addEventListener('click', () => {
      const target = btn.getAttribute('data-tab-target');
      switchTab(target);
    });
  });
}

function switchTab(tabName) {
  currentTab = tabName;
  document.querySelectorAll('[data-tab-pane]').forEach(pane => {
    if (pane.id === `tab-${tabName}`) {
      pane.classList.remove('hidden');
    } else {
      pane.classList.add('hidden');
    }
  });

  document.querySelectorAll('[data-tab-target]').forEach(btn => {
    if (btn.getAttribute('data-tab-target') === tabName) {
      btn.classList.add('bg-indigo-600', 'text-white');
      btn.classList.remove('text-slate-400', 'hover:text-white', 'hover:bg-slate-800');
    } else {
      btn.classList.remove('bg-indigo-600', 'text-white');
      btn.classList.add('text-slate-400', 'hover:text-white', 'hover:bg-slate-800');
    }
  });
}

/**
 * Category Filters and Search
 */
function setupCategoryFilters() {
  const filterBtns = document.querySelectorAll('[data-category-filter]');
  filterBtns.forEach(btn => {
    btn.addEventListener('click', () => {
      filterBtns.forEach(b => {
        b.classList.remove('bg-indigo-600', 'text-white');
        b.classList.add('bg-slate-800', 'text-slate-300');
      });
      btn.classList.add('bg-indigo-600', 'text-white');
      btn.classList.remove('bg-slate-800', 'text-slate-300');

      activeCategory = btn.getAttribute('data-category-filter');
      renderEventsCatalog();
    });
  });
}

function setupSearch() {
  const searchInput = document.getElementById('eventSearchInput');
  if (!searchInput) return;

  searchInput.addEventListener('input', (e) => {
    activeSearchQuery = e.target.value.toLowerCase().trim();
    renderEventsCatalog();
  });
}

/**
 * 1. Event Discovery Catalog Rendering
 */
function renderEventsCatalog() {
  const container = document.getElementById('eventsGrid');
  if (!container) return;

  const data = DataStore.get();
  let events = data.events;

  // Filter Category
  if (activeCategory !== 'ALL') {
    events = events.filter(e => e.category === activeCategory);
  }

  // Filter Search
  if (activeSearchQuery) {
    events = events.filter(e => {
      const titleMatch = e.title.toLowerCase().includes(activeSearchQuery);
      const descMatch = e.description.toLowerCase().includes(activeSearchQuery);
      const orgMatch = (e.organizerName || '').toLowerCase().includes(activeSearchQuery);
      return titleMatch || descMatch || orgMatch;
    });
  }

  if (events.length === 0) {
    container.innerHTML = `
      <div class="col-span-full py-16 text-center text-slate-400">
        <i class="fa-solid fa-calendar-xmark text-5xl mb-4 text-slate-600"></i>
        <h3 class="text-xl font-semibold text-slate-200">No events found</h3>
        <p class="text-sm mt-1">Try clearing your search query or selecting a different category.</p>
      </div>
    `;
    return;
  }

  container.innerHTML = events.map(event => {
    const venue = data.venues.find(v => v.venueId === event.venueId);
    const tiers = data.ticketTiers.filter(t => t.eventId === event.eventId);
    const startingPrice = tiers.length > 0 ? Math.min(...tiers.map(t => t.price)) : 0;
    
    // Total booked vs capacity
    const totalCapacity = tiers.reduce((acc, t) => acc + t.capacity, 0);
    const totalBooked = tiers.reduce((acc, t) => acc + t.bookedCount, 0);
    const isSoldOut = totalCapacity > 0 && totalBooked >= totalCapacity;
    const fillPercent = totalCapacity > 0 ? Math.min(100, Math.round((totalBooked / totalCapacity) * 100)) : 0;

    const formattedDate = new Date(event.eventDate).toLocaleDateString('en-IN', {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
    const formattedTime = new Date(event.eventDate).toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });

    const categoryBadge = {
      CONCERT: 'bg-rose-500/20 text-rose-300 border-rose-500/40',
      CONFERENCE: 'bg-blue-500/20 text-blue-300 border-blue-500/40',
      WORKSHOP: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
      SEMINAR: 'bg-amber-500/20 text-amber-300 border-amber-500/40'
    }[event.category] || 'bg-slate-700 text-slate-300';

    return `
      <div class="glass-panel rounded-2xl overflow-hidden border border-slate-700/60 hover:border-indigo-500/60 transition-all duration-300 group flex flex-col justify-between hover:shadow-2xl hover:shadow-indigo-500/10">
        <div>
          <!-- Banner -->
          <div class="relative h-48 overflow-hidden">
            <img src="${event.banner}" alt="${event.title}" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
            <div class="absolute inset-0 bg-gradient-to-t from-slate-900 via-transparent to-transparent"></div>
            <div class="absolute top-3 left-3">
              <span class="px-2.5 py-1 text-xs font-bold rounded-lg uppercase tracking-wider border ${categoryBadge}">
                ${event.category}
              </span>
            </div>
            ${isSoldOut ? `
              <div class="absolute top-3 right-3 bg-rose-600/90 text-white text-xs font-bold px-3 py-1 rounded-lg backdrop-blur-md">
                SOLD OUT
              </div>
            ` : ''}
          </div>

          <!-- Body -->
          <div class="p-5">
            <div class="flex items-center gap-2 text-xs text-indigo-400 font-semibold mb-2">
              <i class="fa-regular fa-clock"></i>
              <span>${formattedDate} &bull; ${formattedTime}</span>
            </div>
            <h3 class="text-lg font-bold text-white group-hover:text-indigo-300 transition-colors line-clamp-1">
              ${event.title}
            </h3>
            <p class="text-sm text-slate-400 mt-2 line-clamp-2 leading-relaxed">
              ${event.description}
            </p>

            <!-- Venue & Organizer -->
            <div class="mt-4 pt-4 border-t border-slate-800/80 space-y-2 text-xs text-slate-400">
              <div class="flex items-center gap-2">
                <i class="fa-solid fa-location-dot text-slate-500 w-4"></i>
                <span class="truncate">${venue ? `${venue.name}, ${venue.city}` : 'Venue TBA'}</span>
              </div>
              <div class="flex items-center gap-2">
                <i class="fa-solid fa-user-tie text-slate-500 w-4"></i>
                <span class="truncate">By ${event.organizerName}</span>
              </div>
            </div>

            <!-- Capacity Bar -->
            <div class="mt-4">
              <div class="flex justify-between text-xs mb-1">
                <span class="text-slate-400">Booked Seats</span>
                <span class="font-semibold ${fillPercent > 90 ? 'text-rose-400' : 'text-emerald-400'}">${fillPercent}% (${totalBooked}/${totalCapacity})</span>
              </div>
              <div class="w-full bg-slate-800 rounded-full h-1.5 overflow-hidden">
                <div class="h-full rounded-full ${fillPercent > 90 ? 'bg-rose-500' : 'bg-emerald-500'}" style="width: ${fillPercent}%"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Card Footer -->
        <div class="p-5 bg-slate-900/60 border-t border-slate-800/80 flex items-center justify-between">
          <div>
            <div class="text-[11px] text-slate-400">Starts from</div>
            <div class="text-lg font-bold text-white">₹${startingPrice.toLocaleString('en-IN')}</div>
          </div>
          <button 
            onclick="openEventDetailsModal('${event.eventId}')"
            class="px-4 py-2 text-sm font-semibold rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white transition-all shadow-lg shadow-indigo-600/30 flex items-center gap-2">
            <span>View & Book</span>
            <i class="fa-solid fa-arrow-right text-xs"></i>
          </button>
        </div>
      </div>
    `;
  }).join('');
}

/**
 * 2. Event Details & Ticket Selection Modal
 */
function openEventDetailsModal(eventId) {
  const data = DataStore.get();
  const event = data.events.find(e => e.eventId === eventId);
  const venue = data.venues.find(v => v.venueId === event?.venueId);
  const tiers = data.ticketTiers.filter(t => t.eventId === eventId);

  if (!event) return;
  selectedEventForBooking = event;

  const modal = document.getElementById('eventDetailsModal');
  const content = document.getElementById('eventDetailsContent');

  const formattedDate = new Date(event.eventDate).toLocaleDateString('en-IN', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric'
  });
  const formattedTime = new Date(event.eventDate).toLocaleTimeString('en-IN', {
    hour: '2-digit',
    minute: '2-digit'
  });

  content.innerHTML = `
    <!-- Modal Header Banner -->
    <div class="relative h-64 rounded-2xl overflow-hidden mb-6">
      <img src="${event.banner}" alt="${event.title}" class="w-full h-full object-cover" />
      <div class="absolute inset-0 bg-gradient-to-t from-slate-950 via-slate-950/40 to-transparent"></div>
      <div class="absolute bottom-4 left-6 right-6">
        <span class="px-3 py-1 text-xs font-bold rounded-lg uppercase tracking-wider bg-indigo-600 text-white mb-2 inline-block">
          ${event.category}
        </span>
        <h2 class="text-2xl md:text-3xl font-extrabold text-white">${event.title}</h2>
      </div>
    </div>

    <!-- Event Info Grid -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="md:col-span-2 space-y-4">
        <div>
          <h4 class="text-sm font-bold uppercase tracking-wider text-indigo-400 mb-1">About the Event</h4>
          <p class="text-slate-300 text-sm leading-relaxed">${event.description}</p>
        </div>

        <!-- Dynamic Category Specific Meta -->
        ${event.category === 'CONCERT' ? `
          <div class="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
            <h5 class="text-xs font-bold text-rose-400 uppercase tracking-wider"><i class="fa-solid fa-guitar mr-1"></i> Concert Headliner & Sound</h5>
            <div class="text-sm text-white font-semibold">${event.headlinerArtist || 'Celebrated Artists'}</div>
            <div class="text-xs text-slate-400">Audio Rig: ${event.soundSystem || 'High Fidelity Concert Audio'}</div>
          </div>
        ` : ''}

        ${event.category === 'CONFERENCE' ? `
          <div class="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
            <h5 class="text-xs font-bold text-blue-400 uppercase tracking-wider"><i class="fa-solid fa-microphone mr-1"></i> Keynote Speakers & Tracks</h5>
            <div class="flex flex-wrap gap-2">
              ${(event.keynoteSpeakers || []).map(s => `<span class="px-2.5 py-1 text-xs rounded-lg bg-blue-500/20 text-blue-300 border border-blue-500/30">${s}</span>`).join('')}
            </div>
            <div class="text-xs text-slate-400 mt-2">Tracks: ${(event.tracks || []).join(' &bull; ')}</div>
          </div>
        ` : ''}

        ${event.category === 'WORKSHOP' ? `
          <div class="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
            <h5 class="text-xs font-bold text-emerald-400 uppercase tracking-wider"><i class="fa-solid fa-laptop-code mr-1"></i> Workshop Lab Overview</h5>
            <div class="text-sm text-white">Lead Instructor: <span class="font-semibold text-emerald-300">${event.instructor || 'Specialized Instructor'}</span></div>
            <div class="text-xs text-slate-400">Prerequisites: ${event.prerequisites || 'None specified'}</div>
          </div>
        ` : ''}
      </div>

      <!-- Quick Details Sidebar -->
      <div class="space-y-4 p-4 rounded-2xl bg-slate-900/80 border border-slate-800 h-fit">
        <div>
          <div class="text-xs text-slate-400">Date & Time</div>
          <div class="text-sm font-semibold text-white mt-0.5">${formattedDate}</div>
          <div class="text-xs text-indigo-400">${formattedTime}</div>
        </div>
        <div class="pt-3 border-t border-slate-800">
          <div class="text-xs text-slate-400">Venue Location</div>
          <div class="text-sm font-semibold text-white mt-0.5">${venue ? venue.name : 'Main Arena'}</div>
          <div class="text-xs text-slate-400">${venue ? venue.address : ''}, ${venue ? venue.city : ''}</div>
        </div>
        <div class="pt-3 border-t border-slate-800">
          <div class="text-xs text-slate-400">Organizer</div>
          <div class="text-sm font-semibold text-white mt-0.5">${event.organizerName}</div>
        </div>
      </div>
    </div>

    <!-- Available Ticket Tiers -->
    <div>
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-lg font-bold text-white flex items-center gap-2">
          <i class="fa-solid fa-ticket text-indigo-400"></i>
          <span>Select Ticket Tier</span>
        </h3>
        <span class="text-xs text-slate-400">Max 4 tickets per attendee rule enforced</span>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        ${tiers.map(tier => {
          const remaining = tier.capacity - tier.bookedCount;
          const soldOut = remaining <= 0;

          return `
            <div class="rounded-xl p-4 border transition-all ${soldOut ? 'bg-slate-900/50 border-rose-900/40 opacity-90' : 'bg-slate-900/90 border-slate-700/80 hover:border-indigo-500'} flex flex-col justify-between">
              <div>
                <div class="flex justify-between items-start mb-2">
                  <h4 class="font-bold text-white">${tier.tierName}</h4>
                  <span class="text-lg font-extrabold ${soldOut ? 'text-slate-400' : 'text-emerald-400'}">₹${tier.price.toLocaleString('en-IN')}</span>
                </div>
                
                <div class="mb-3">
                  ${soldOut ? `
                    <span class="px-2 py-0.5 text-xs font-semibold rounded bg-rose-500/20 text-rose-300 border border-rose-500/30">
                      SOLD OUT (Waitlist Available)
                    </span>
                  ` : `
                    <span class="px-2 py-0.5 text-xs font-semibold rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                      ${remaining} seats remaining
                    </span>
                  `}
                </div>

                <ul class="text-xs text-slate-400 space-y-1.5 mb-4">
                  ${(tier.perks || ['Standard Entry']).map(p => `
                    <li class="flex items-center gap-1.5">
                      <i class="fa-solid fa-check text-indigo-400 text-[10px]"></i>
                      <span>${p}</span>
                    </li>
                  `).join('')}
                </ul>
              </div>

              ${soldOut ? `
                <button 
                  onclick="triggerWaitlistFlow('${event.eventId}', '${tier.tierId}')"
                  class="w-full py-2.5 px-4 rounded-xl font-semibold text-xs bg-amber-600 hover:bg-amber-500 text-white transition-all flex items-center justify-center gap-2 shadow-lg shadow-amber-600/20">
                  <i class="fa-solid fa-clock-rotate-left"></i>
                  <span>Join FIFO Waitlist</span>
                </button>
              ` : `
                <button 
                  onclick="openCheckoutModal('${event.eventId}', '${tier.tierId}')"
                  class="w-full py-2.5 px-4 rounded-xl font-semibold text-xs bg-indigo-600 hover:bg-indigo-500 text-white transition-all flex items-center justify-center gap-2 shadow-lg shadow-indigo-600/30">
                  <i class="fa-solid fa-cart-shopping"></i>
                  <span>Book Tickets</span>
                </button>
              `}
            </div>
          `;
        }).join('')}
      </div>
    </div>
  `;

  modal.classList.remove('hidden');
}

function closeEventDetailsModal() {
  document.getElementById('eventDetailsModal').classList.add('hidden');
}

/**
 * 3. Checkout Modal & Booking Execution
 */
function openCheckoutModal(eventId, tierId) {
  const data = DataStore.get();
  const event = data.events.find(e => e.eventId === eventId);
  const tier = data.ticketTiers.find(t => t.tierId === tierId);
  const user = AuthService.getCurrentUser();

  if (!event || !tier) return;
  selectedEventForBooking = event;
  selectedTierForBooking = tier;
  bookingQuantity = 1;

  // Check how many tickets user already has
  const existingTickets = BookingEngine.getAttendeeTicketCount(user.userId, eventId);
  const maxAllowedToBook = Math.min(4 - existingTickets, tier.capacity - tier.bookedCount);

  if (maxAllowedToBook <= 0) {
    showToast(`You have already booked ${existingTickets}/4 allowed tickets for this event.`, 'warning');
    return;
  }

  const modal = document.getElementById('checkoutModal');
  const content = document.getElementById('checkoutContent');

  content.innerHTML = `
    <div class="space-y-5">
      <!-- Order Summary Card -->
      <div class="p-4 rounded-xl bg-slate-900 border border-slate-800">
        <div class="text-xs text-indigo-400 font-semibold mb-1">Booking For</div>
        <h4 class="text-base font-bold text-white">${event.title}</h4>
        <div class="flex justify-between items-center text-sm text-slate-300 mt-2">
          <span>Tier: <strong>${tier.tierName}</strong></span>
          <span class="font-bold text-emerald-400">₹${tier.price.toLocaleString('en-IN')} / ticket</span>
        </div>
      </div>

      <!-- Quantity Selector with 4 Ticket Limit -->
      <div>
        <label class="block text-xs font-bold uppercase text-slate-400 mb-2">
          Select Quantity (Max 4 per attendee)
        </label>
        <div class="flex items-center gap-4">
          <div class="flex items-center border border-slate-700 rounded-xl bg-slate-900 overflow-hidden">
            <button onclick="changeQuantity(-1, ${maxAllowedToBook})" class="px-4 py-2 hover:bg-slate-800 text-white font-bold transition-colors">-</button>
            <span id="ticketQuantityDisplay" class="px-6 py-2 text-white font-bold text-base">1</span>
            <button onclick="changeQuantity(1, ${maxAllowedToBook})" class="px-4 py-2 hover:bg-slate-800 text-white font-bold transition-colors">+</button>
          </div>
          <span class="text-xs text-slate-400">Currently owned: ${existingTickets} | Limit: 4 max</span>
        </div>
      </div>

      <!-- Attendee Information Confirmation -->
      <div class="p-4 rounded-xl bg-slate-900/60 border border-slate-800 space-y-2 text-xs">
        <div class="text-slate-400 font-semibold">Attendee Details:</div>
        <div class="text-white font-medium flex justify-between">
          <span>Name: ${user.name}</span>
          <span>Role: ${user.role}</span>
        </div>
        <div class="text-slate-400">Email: ${user.email}</div>
      </div>

      <!-- Payment Method -->
      <div>
        <label class="block text-xs font-bold uppercase text-slate-400 mb-2">Simulated Payment Method</label>
        <select id="checkoutPaymentMethod" class="w-full px-4 py-2.5 rounded-xl bg-slate-900 border border-slate-700 text-white text-sm focus:border-indigo-500 focus:outline-none">
          <option value="UPI">Instant UPI (GooglePay / PhonePe / Paytm)</option>
          <option value="Credit Card">Credit / Debit Card</option>
          <option value="NetBanking">Net Banking</option>
        </select>
      </div>

      <!-- Pricing Breakdown -->
      <div class="p-4 rounded-xl bg-slate-950 border border-slate-800 space-y-2 text-sm">
        <div class="flex justify-between text-slate-400">
          <span>Base Price (₹${tier.price} &times; <span id="summaryQty">1</span>)</span>
          <span id="summaryBasePrice">₹${tier.price}</span>
        </div>
        <div class="flex justify-between text-slate-400">
          <span>Convenience / GST Fee (0% Waiver)</span>
          <span class="text-emerald-400">₹0</span>
        </div>
        <div class="pt-2 border-t border-slate-800 flex justify-between font-bold text-white text-base">
          <span>Total Amount</span>
          <span id="summaryTotalPrice" class="text-indigo-400">₹${tier.price}</span>
        </div>
      </div>

      <!-- Confirm Action -->
      <button 
        onclick="executeBooking()"
        class="w-full py-3 rounded-xl bg-indigo-600 hover:bg-indigo-500 font-bold text-white shadow-xl shadow-indigo-600/30 transition-all flex items-center justify-center gap-2">
        <i class="fa-solid fa-lock text-sm"></i>
        <span>Confirm & Generate Digital Tickets</span>
      </button>
    </div>
  `;

  modal.classList.remove('hidden');
}

function changeQuantity(delta, maxAllowed) {
  bookingQuantity += delta;
  if (bookingQuantity < 1) bookingQuantity = 1;
  if (bookingQuantity > maxAllowed) {
    bookingQuantity = maxAllowed;
    showToast(`Reached ticket limit (${maxAllowed} max available for you)`, 'warning');
  }

  document.getElementById('ticketQuantityDisplay').textContent = bookingQuantity;
  document.getElementById('summaryQty').textContent = bookingQuantity;

  const total = selectedTierForBooking.price * bookingQuantity;
  document.getElementById('summaryBasePrice').textContent = `₹${total.toLocaleString('en-IN')}`;
  document.getElementById('summaryTotalPrice').textContent = `₹${total.toLocaleString('en-IN')}`;
}

function closeCheckoutModal() {
  document.getElementById('checkoutModal').classList.add('hidden');
}

function executeBooking() {
  const user = AuthService.getCurrentUser();
  const paymentMethod = document.getElementById('checkoutPaymentMethod').value;

  try {
    const result = BookingEngine.bookTicket({
      eventId: selectedEventForBooking.eventId,
      tierId: selectedTierForBooking.tierId,
      quantity: bookingQuantity,
      attendee: user,
      paymentMethod
    });

    closeCheckoutModal();
    closeEventDetailsModal();
    showToast(`Success! ${bookingQuantity} ticket(s) booked successfully.`, 'success');

    // Switch to tickets tab and display the newly generated ticket
    switchTab('my-tickets');
    if (result.tickets.length > 0) {
      setTimeout(() => {
        openTicketPassModal(result.tickets[0].ticketId);
      }, 400);
    }
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/**
 * 4. Waitlist Queue Action
 */
function triggerWaitlistFlow(eventId, tierId) {
  const user = AuthService.getCurrentUser();
  try {
    const entry = WaitlistEngine.enqueue({
      eventId,
      tierId,
      attendee: user
    });

    closeEventDetailsModal();
    showToast(`Enqueued! You are #${entry.queuePosition} on the FIFO Waitlist for ${entry.tierName}.`, 'info');
    switchTab('my-tickets');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/**
 * 5. My Tickets & Waitlist View
 */
function renderMyTickets() {
  const user = AuthService.getCurrentUser();
  const ticketsContainer = document.getElementById('myTicketsList');
  const waitlistContainer = document.getElementById('myWaitlistList');

  if (!ticketsContainer) return;

  const tickets = BookingEngine.getAttendeeTickets(user.userId);
  const waitlist = WaitlistEngine.getAttendeeWaitlist(user.userId);

  // Tickets
  if (tickets.length === 0) {
    ticketsContainer.innerHTML = `
      <div class="col-span-full py-12 text-center text-slate-500">
        <i class="fa-solid fa-ticket-simple text-4xl mb-3 text-slate-600"></i>
        <p class="text-sm">You haven't booked any tickets yet.</p>
        <button onclick="switchTab('events')" class="mt-3 px-4 py-1.5 text-xs font-semibold rounded-lg bg-indigo-600 text-white">Browse Events</button>
      </div>
    `;
  } else {
    ticketsContainer.innerHTML = tickets.map(ticket => {
      const isCancelled = ticket.status === 'CANCELLED';
      const isCheckedIn = ticket.checkedIn;

      return `
        <div class="glass-panel rounded-2xl p-5 border ${isCancelled ? 'border-rose-900/40 opacity-70' : 'border-slate-800'} flex flex-col justify-between">
          <div>
            <div class="flex justify-between items-start mb-2">
              <span class="text-xs font-bold text-indigo-400 font-mono">${ticket.ticketId}</span>
              ${isCancelled ? `
                <span class="px-2 py-0.5 text-[11px] font-bold rounded bg-rose-500/20 text-rose-300 border border-rose-500/30">CANCELLED</span>
              ` : isCheckedIn ? `
                <span class="px-2 py-0.5 text-[11px] font-bold rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">CHECKED IN</span>
              ` : `
                <span class="px-2 py-0.5 text-[11px] font-bold rounded bg-blue-500/20 text-blue-300 border border-blue-500/30">CONFIRMED</span>
              `}
            </div>

            <h4 class="text-base font-bold text-white mb-1">${ticket.eventTitle}</h4>
            <div class="text-xs text-slate-400 flex items-center gap-1.5 mb-3">
              <i class="fa-solid fa-location-dot text-slate-500"></i>
              <span class="truncate">${ticket.venueName}</span>
            </div>

            <div class="p-3 rounded-xl bg-slate-900/80 border border-slate-800 text-xs space-y-1">
              <div class="flex justify-between">
                <span class="text-slate-400">Tier:</span>
                <span class="font-semibold text-white">${ticket.tierName}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-slate-400">Price Paid:</span>
                <span class="font-semibold text-emerald-400">₹${ticket.price.toLocaleString('en-IN')}</span>
              </div>
            </div>
          </div>

          <div class="mt-4 pt-4 border-t border-slate-800/80 flex items-center gap-2">
            ${!isCancelled ? `
              <button 
                onclick="openTicketPassModal('${ticket.ticketId}')"
                class="flex-1 py-2 text-xs font-semibold rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white transition-all flex items-center justify-center gap-1.5">
                <i class="fa-solid fa-qrcode"></i>
                <span>View Digital Pass</span>
              </button>
              ${!isCheckedIn ? `
                <button 
                  onclick="confirmCancelTicket('${ticket.ticketId}')"
                  class="p-2 text-xs font-semibold rounded-xl bg-slate-800 hover:bg-rose-950 text-slate-400 hover:text-rose-400 border border-slate-700 transition-all" title="Cancel Ticket">
                  <i class="fa-solid fa-xmark"></i>
                </button>
              ` : ''}
            ` : `
              <div class="w-full text-center text-xs text-slate-500 py-1">Released to waitlist</div>
            `}
          </div>
        </div>
      `;
    }).join('');
  }

  // Waitlist
  if (waitlistContainer) {
    if (waitlist.length === 0) {
      waitlistContainer.innerHTML = `<p class="text-xs text-slate-500 text-center py-4">No active waitlist queue entries.</p>`;
    } else {
      waitlistContainer.innerHTML = waitlist.map(entry => {
        const isPromoted = entry.status === 'PROMOTED';
        return `
          <div class="p-4 rounded-xl ${isPromoted ? 'bg-emerald-950/30 border-emerald-500/40' : 'bg-slate-900/90 border-slate-800'} border flex items-center justify-between">
            <div>
              <div class="flex items-center gap-2">
                <span class="text-sm font-bold text-white">${entry.eventTitle}</span>
                ${isPromoted ? `
                  <span class="px-2 py-0.5 text-[10px] font-bold rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/40">PROMOTED & ISSUED</span>
                ` : `
                  <span class="px-2 py-0.5 text-[10px] font-bold rounded bg-amber-500/20 text-amber-300 border border-amber-500/40">WAITING</span>
                `}
              </div>
              <div class="text-xs text-slate-400 mt-1">
                Tier: <strong class="text-slate-200">${entry.tierName}</strong> | Entry ID: <code class="text-indigo-400">${entry.waitlistId}</code>
              </div>
            </div>
            <div class="text-right">
              ${isPromoted ? `
                <div class="text-xs font-bold text-emerald-400 flex items-center gap-1">
                  <i class="fa-solid fa-circle-check"></i>
                  <span>Ticket Ready</span>
                </div>
              ` : `
                <div class="text-xs text-slate-400">Position in Queue</div>
                <div class="text-lg font-extrabold text-amber-400">#${entry.queuePosition}</div>
              `}
            </div>
          </div>
        `;
      }).join('');
    }
  }
}

/**
 * 6. Digital QR Ticket Pass Modal
 */
function openTicketPassModal(ticketId) {
  const data = DataStore.get();
  const ticket = data.tickets.find(t => t.ticketId === ticketId);
  if (!ticket) return;

  const modal = document.getElementById('ticketPassModal');
  const content = document.getElementById('ticketPassContent');

  const formattedDate = new Date(ticket.eventDate).toLocaleDateString('en-IN', {
    weekday: 'long',
    month: 'short',
    day: 'numeric',
    year: 'numeric'
  });
  const formattedTime = new Date(ticket.eventDate).toLocaleTimeString('en-IN', {
    hour: '2-digit',
    minute: '2-digit'
  });

  content.innerHTML = `
    <div class="ticket-pass p-6 text-white max-w-sm mx-auto">
      <!-- Pass Header -->
      <div class="flex justify-between items-center pb-4 border-b border-indigo-400/20">
        <div>
          <div class="text-[10px] uppercase tracking-widest text-indigo-300 font-bold">EventFlow Digital Pass</div>
          <div class="text-xs text-slate-300 font-mono">${ticket.ticketId}</div>
        </div>
        <span class="px-2 py-0.5 text-[10px] font-bold rounded-full bg-emerald-500/30 text-emerald-200 border border-emerald-400/40">
          ${ticket.checkedIn ? 'CHECKED IN' : 'VERIFIED'}
        </span>
      </div>

      <!-- Main Event Info -->
      <div class="py-5">
        <h3 class="text-xl font-extrabold tracking-tight leading-snug">${ticket.eventTitle}</h3>
        <div class="text-xs text-indigo-200 mt-1 flex items-center gap-1.5">
          <i class="fa-solid fa-location-dot"></i>
          <span>${ticket.venueName}</span>
        </div>
      </div>

      <!-- Ticket Details Grid -->
      <div class="grid grid-cols-2 gap-3 py-3 border-t border-indigo-400/20 text-xs">
        <div>
          <div class="text-[10px] text-indigo-300">DATE & TIME</div>
          <div class="font-bold text-white mt-0.5">${formattedDate}</div>
          <div class="text-[11px] text-indigo-200">${formattedTime}</div>
        </div>
        <div>
          <div class="text-[10px] text-indigo-300">TIER</div>
          <div class="font-bold text-white mt-0.5">${ticket.tierName}</div>
          <div class="text-[11px] text-emerald-300 font-semibold">₹${ticket.price.toLocaleString('en-IN')}</div>
        </div>
      </div>

      <!-- Perforated Cutout Line -->
      <div class="ticket-perforation my-4"></div>

      <!-- Attendee & QR Code Area -->
      <div class="flex items-center justify-between pt-2">
        <div>
          <div class="text-[10px] text-indigo-300">ATTENDEE</div>
          <div class="font-bold text-sm text-white">${ticket.attendeeName}</div>
          <div class="text-[10px] text-indigo-200 font-mono mt-0.5 truncate max-w-[140px]">${ticket.attendeeEmail}</div>
        </div>

        <!-- Rendered QR Code Container -->
        <div class="p-2 rounded-xl bg-white shadow-md text-center">
          <div id="ticketQrCanvas" class="w-24 h-24 flex items-center justify-center"></div>
        </div>
      </div>
      
      <div class="text-[10px] text-center text-indigo-300/60 mt-4 tracking-wider uppercase font-mono">
        Scan at Gate &bull; Single Entry Valid
      </div>
    </div>

    <!-- Action Buttons -->
    <div class="flex gap-3 mt-6 no-print">
      <button onclick="window.print()" class="flex-1 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-white font-semibold text-xs flex items-center justify-center gap-2 border border-slate-700">
        <i class="fa-solid fa-print"></i>
        <span>Print Ticket</span>
      </button>
      <button onclick="closeTicketPassModal()" class="flex-1 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs flex items-center justify-center gap-2 shadow-lg shadow-indigo-600/30">
        <span>Close Pass</span>
      </button>
    </div>
  `;

  modal.classList.remove('hidden');

  // Render High-Resolution SVG/Canvas QR Code
  setTimeout(() => {
    generateQrSvg('ticketQrCanvas', ticket.qrToken);
  }, 50);
}

function closeTicketPassModal() {
  document.getElementById('ticketPassModal').classList.add('hidden');
}

/**
 * In-memory Zero-Dependency QR Code Visual Pattern Generator
 */
function generateQrSvg(containerId, qrToken) {
  const container = document.getElementById(containerId);
  if (!container) return;

  // Simple deterministic visual matrix pattern representing the QR token
  let hash = 0;
  for (let i = 0; i < qrToken.length; i++) {
    hash = (hash << 5) - hash + qrToken.charCodeAt(i);
    hash |= 0;
  }

  const size = 17; // 17x17 grid
  let svgHtml = `<svg viewBox="0 0 ${size} ${size}" class="w-full h-full text-slate-900" fill="currentColor">`;

  for (let r = 0; r < size; r++) {
    for (let c = 0; c < size; c++) {
      // Corner position finder patterns
      const isTopLeft = (r < 4 && c < 4);
      const isTopRight = (r < 4 && c >= size - 4);
      const isBottomLeft = (r >= size - 4 && c < 4);

      if (isTopLeft || isTopRight || isBottomLeft) {
        if ((r === 0 || r === 3 || c === 0 || c === 3) && isTopLeft) svgHtml += `<rect x="${c}" y="${r}" width="1" height="1" />`;
        else if ((r === 1 && c === 1) && isTopLeft) svgHtml += `<rect x="${c}" y="${r}" width="2" height="2" />`;
        else if ((r === 0 || r === 3 || c === size - 4 || c === size - 1) && isTopRight) svgHtml += `<rect x="${c}" y="${r}" width="1" height="1" />`;
        else if ((r === 1 && c === size - 3) && isTopRight) svgHtml += `<rect x="${c}" y="${r}" width="2" height="2" />`;
        else if ((r === size - 4 || r === size - 1 || c === 0 || c === 3) && isBottomLeft) svgHtml += `<rect x="${c}" y="${r}" width="1" height="1" />`;
        else if ((r === size - 3 && c === 1) && isBottomLeft) svgHtml += `<rect x="${c}" y="${r}" width="2" height="2" />`;
      } else {
        // Deterministic pseudo-random pattern based on token
        const bit = ((hash ^ (r * 31 + c * 17)) & 1);
        if (bit === 1) {
          svgHtml += `<rect x="${c}" y="${r}" width="1" height="1" />`;
        }
      }
    }
  }
  svgHtml += `</svg>`;
  container.innerHTML = svgHtml;
}

/**
 * 7. Ticket Cancellation with Auto-Promotion Demonstration
 */
function confirmCancelTicket(ticketId) {
  if (confirm(`Are you sure you want to cancel ticket ${ticketId}? This action cannot be undone.`)) {
    try {
      const result = BookingEngine.cancelTicket(ticketId);
      showToast(`Ticket ${ticketId} cancelled. Seat released.`, 'info');

      if (result.promotedEntry) {
        // Celebratory alert for the auto-promotion trigger!
        setTimeout(() => {
          showToast(`⚡ Waitlist Auto-Promotion Triggered! ${result.promotedEntry.promotedEntry.attendeeName} was promoted from the FIFO queue and issued ticket ${result.promotedEntry.issuedTicket.ticketId}!`, 'success');
        }, 600);
      }
    } catch (err) {
      showToast(err.message, 'error');
    }
  }
}

/**
 * 8. Organizer Studio & Management Portal
 */
function renderOrganizerDashboard() {
  const user = AuthService.getCurrentUser();
  const metrics = AnalyticsService.getOrganizerMetrics(user.userId);

  const countElem = document.getElementById('orgEventCount');
  const revenueElem = document.getElementById('orgTotalRevenue');
  const ticketsElem = document.getElementById('orgTicketsSold');
  const eventsListElem = document.getElementById('orgEventsTable');

  if (countElem) countElem.textContent = metrics.eventCount;
  if (revenueElem) revenueElem.textContent = `₹${metrics.totalRevenue.toLocaleString('en-IN')}`;
  if (ticketsElem) ticketsElem.textContent = `${metrics.totalBooked} / ${metrics.totalCapacity}`;

  if (eventsListElem) {
    if (metrics.events.length === 0) {
      eventsListElem.innerHTML = `<tr><td colspan="5" class="py-8 text-center text-slate-500">No events created by this organizer yet.</td></tr>`;
    } else {
      eventsListElem.innerHTML = metrics.events.map(event => {
        return `
          <tr class="border-b border-slate-800/80 hover:bg-slate-800/40 text-xs">
            <td class="py-3 px-4 font-semibold text-white">${event.title}</td>
            <td class="py-3 px-4 text-slate-400">${event.category}</td>
            <td class="py-3 px-4 text-slate-400">${new Date(event.eventDate).toLocaleDateString()}</td>
            <td class="py-3 px-4">
              <span class="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-500/20 text-emerald-300">${event.status}</span>
            </td>
            <td class="py-3 px-4 text-right">
              <button 
                onclick="AnalyticsService.exportAttendeeManifestCSV('${event.eventId}')"
                class="px-3 py-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-[11px] inline-flex items-center gap-1.5">
                <i class="fa-solid fa-file-csv"></i>
                <span>Manifest CSV</span>
              </button>
            </td>
          </tr>
        `;
      }).join('');
    }
  }
}

/**
 * 9. Volunteer Gate Scanner Interface
 */
function renderGateScanner() {
  const stats = GateScanner.getGateStats();

  const totalElem = document.getElementById('scannerTotalIssued');
  const checkedInElem = document.getElementById('scannerTotalCheckedIn');
  const turnoutElem = document.getElementById('scannerTurnoutRate');
  const logsContainer = document.getElementById('scannerCheckinLogs');

  if (totalElem) totalElem.textContent = stats.totalIssued;
  if (checkedInElem) checkedInElem.textContent = stats.totalCheckedIn;
  if (turnoutElem) turnoutElem.textContent = `${stats.turnoutRate}%`;

  if (logsContainer) {
    if (stats.recentCheckins.length === 0) {
      logsContainer.innerHTML = `<p class="text-xs text-slate-500 text-center py-4">No check-ins logged yet today.</p>`;
    } else {
      logsContainer.innerHTML = stats.recentCheckins.map(c => `
        <div class="p-3 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-between text-xs">
          <div>
            <div class="font-bold text-white">${c.ticketId}</div>
            <div class="text-[11px] text-slate-400">${c.gate} &bull; Validator: ${c.volunteerName}</div>
          </div>
          <div class="text-right">
            <span class="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-500/20 text-emerald-300">PASS</span>
            <div class="text-[10px] text-slate-500 mt-0.5">${new Date(c.checkinTime).toLocaleTimeString()}</div>
          </div>
        </div>
      `).join('');
    }
  }
}

function handleScannerSubmit() {
  const input = document.getElementById('scannerTicketInput');
  if (!input || !input.value.trim()) return;

  const user = AuthService.getCurrentUser();
  const result = GateScanner.validateAndCheckIn(input.value.trim(), user, user.assignedArea || 'Main Gate');
  const feedbackBox = document.getElementById('scannerResultBox');

  if (!feedbackBox) return;
  feedbackBox.classList.remove('hidden');

  if (result.success) {
    feedbackBox.className = 'p-4 rounded-xl bg-emerald-950/60 border border-emerald-500/60 text-emerald-200 text-sm flex items-start gap-3';
    feedbackBox.innerHTML = `
      <i class="fa-solid fa-circle-check text-xl text-emerald-400 mt-0.5"></i>
      <div>
        <div class="font-bold text-base text-white">ACCESS GRANTED [VALID]</div>
        <div>${result.message}</div>
        <div class="text-xs text-emerald-400 mt-1">Ticket Code: ${result.ticket.ticketId} &bull; Pass Type: ${result.ticket.tierName}</div>
      </div>
    `;
    input.value = '';
    showToast(`Checked in: ${result.ticket.attendeeName}`, 'success');
  } else {
    feedbackBox.className = 'p-4 rounded-xl bg-rose-950/60 border border-rose-500/60 text-rose-200 text-sm flex items-start gap-3';
    feedbackBox.innerHTML = `
      <i class="fa-solid fa-circle-xmark text-xl text-rose-400 mt-0.5"></i>
      <div>
        <div class="font-bold text-base text-white">ACCESS DENIED</div>
        <div>${result.message}</div>
      </div>
    `;
    showToast(result.message, 'error');
  }

  renderGateScanner();
}

/**
 * 10. Admin Platform Overview
 */
function renderAdminDashboard() {
  const metrics = AnalyticsService.getAdminMetrics();

  const revElem = document.getElementById('adminPlatformRevenue');
  const eventsElem = document.getElementById('adminTotalEvents');
  const usersElem = document.getElementById('adminTotalUsers');
  const dbHealthTable = document.getElementById('adminDbHealthTable');

  if (revElem) revElem.textContent = `₹${metrics.totalRevenue.toLocaleString('en-IN')}`;
  if (eventsElem) eventsElem.textContent = metrics.totalEvents;
  if (usersElem) usersElem.textContent = metrics.totalUsers;

  if (dbHealthTable) {
    dbHealthTable.innerHTML = metrics.dbHealth.map(row => `
      <tr class="border-b border-slate-800/80 hover:bg-slate-800/40 text-xs">
        <td class="py-2.5 px-4 font-mono font-semibold text-indigo-300">${row.table}</td>
        <td class="py-2.5 px-4 font-bold text-white">${row.rows}</td>
        <td class="py-2.5 px-4">
          <span class="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-500/20 text-emerald-300">
            ${row.status}
          </span>
        </td>
      </tr>
    `).join('');
  }
}

/**
 * Reset Demo Data
 */
function resetPlatformData() {
  if (confirm('Reset all frontend data to initial state from Assessment 2 seed data?')) {
    DataStore.reset();
    showToast('Platform data reset to seed state.', 'info');
  }
}
