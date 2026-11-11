/**
 * EventFlow - Authentication & Role-Based Session Controller
 * Reflects Module 1 (AuthUser, Admin, Organiser, AuthAttendee, Volunteer)
 */

const AUTH_STORAGE_KEY = 'EVENTFLOW_CURRENT_USER';

class AuthService {
  static getCurrentUser() {
    const saved = localStorage.getItem(AUTH_STORAGE_KEY);
    if (saved) {
      try {
        return JSON.parse(saved);
      } catch (e) {
        // fallback
      }
    }
    // Default fallback to Attendee Aarav Sharma
    const defaultUser = {
      userId: 'USR-1010',
      name: 'Aarav Sharma',
      email: 'aarav.sharma@gmail.com',
      role: 'ATTENDEE',
      city: 'Bengaluru',
      avatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=80'
    };
    this.setCurrentUser(defaultUser);
    return defaultUser;
  }

  static setCurrentUser(user) {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(user));
    window.dispatchEvent(new CustomEvent('eventflow:authchanged', { detail: user }));
  }

  static switchRole(roleName) {
    const data = DataStore.get();
    const found = data.users.find(u => u.role === roleName);
    if (found) {
      this.setCurrentUser(found);
      return found;
    }
    return this.getCurrentUser();
  }

  static login(email, password) {
    const data = DataStore.get();
    const user = data.users.find(u => u.email.toLowerCase() === email.trim().toLowerCase());
    if (!user) {
      throw new Error('[LOGIN FAILED] No account found with this email.');
    }
    if (!password || password.length < 6) {
      throw new Error('[LOGIN FAILED] Password must be at least 6 characters.');
    }
    // In our prototype, password accepted
    this.setCurrentUser(user);
    return user;
  }

  static register({ name, email, password, role, extraInfo }) {
    if (!name || name.trim() === '') {
      throw new Error('Name cannot be empty.');
    }
    if (!email || !email.includes('@')) {
      throw new Error('Please provide a valid email address.');
    }
    if (!password || password.length < 6) {
      throw new Error('Password must be at least 6 characters long.');
    }

    const data = DataStore.get();
    const existing = data.users.find(u => u.email.toLowerCase() === email.trim().toLowerCase());
    if (existing) {
      throw new Error('DuplicateEmailException: An account with this email already exists.');
    }

    const newUserId = 'USR-' + (1000 + data.users.length + 1);
    const newUser = {
      userId: newUserId,
      name: name.trim(),
      email: email.trim().toLowerCase(),
      role: role || 'ATTENDEE',
      city: extraInfo?.city || 'Bengaluru',
      organizationName: extraInfo?.organizationName || null,
      department: extraInfo?.department || null,
      assignedArea: extraInfo?.assignedArea || null,
      avatar: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80'
    };

    data.users.push(newUser);
    DataStore.save(data);
    this.setCurrentUser(newUser);
    return newUser;
  }

  static logout() {
    this.switchRole('ATTENDEE');
  }
}
