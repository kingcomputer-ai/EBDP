/**
 * Ethiopian Business Digital Platform (EBDP)
 * Smart Hybrid API Client Module
 *
 * Supports:
 * 1. Live Spring Boot REST APIs at http://localhost:8080/api (when backend is running)
 * 2. Instant Local Storage Demo DB (automatic fallback if backend server is not running yet)
 */

const API_BASE = '/api';
// ============================================================
// LOCAL STORAGE MOCK DATABASE (Offline Fallback Engine)
// ============================================================
const localDB = {
  initializedKey: 'ebdp_mock_initialized_v3',

  init() {
    if (localStorage.getItem(this.initializedKey)) return;

    // Seed Users
    const users = [
      { id: 1, username: 'admin', email: 'admin@ebdp.et', role: 'ADMIN', enabled: true, createdAt: new Date().toISOString() },
      { id: 2, username: 'abebe_owner', email: 'abebe@gmail.com', role: 'OWNER', enabled: true, createdAt: new Date().toISOString() },
      { id: 3, username: 'tigist_owner', email: 'tigist@gmail.com', role: 'OWNER', enabled: true, createdAt: new Date().toISOString() },
      { id: 4, username: 'kebede_cust', email: 'kebede@gmail.com', role: 'CUSTOMER', enabled: true, createdAt: new Date().toISOString() },
      { id: 5, username: 'almaz_cust', email: 'almaz@gmail.com', role: 'CUSTOMER', enabled: true, createdAt: new Date().toISOString() }
    ];

    // Seed Categories (with local static images)
    const categories = [
      { id: 1, name: 'Shops and Retail', description: 'Supermarkets, mini-marts, clothing stores, traditional Habesha textiles, and local retail shops', imageUrl: '/images/categories/shops-retail.jpg' },
      { id: 2, name: 'Restaurants and Cafes', description: 'Traditional Ethiopian cuisine, modern cafes, coffee shops, bakeries, and dining places', imageUrl: '/images/categories/restaurants-cafes.jpg' },
      { id: 3, name: 'Home Services', description: 'Electrical wiring, plumbing, water tank installation, woodwork, and residential maintenance', imageUrl: '/images/categories/home-services.jpg' },
      { id: 4, name: 'IT and Computer Repair', description: 'Computer diagnostics, laptop repair, network setup, software & mobile phone services', imageUrl: '/images/categories/it-computer-repair.jpg' },
      { id: 5, name: 'Education and Training', description: 'Private tutoring, computer training centers, language academies, and exam preparation', imageUrl: '/images/categories/education-training.svg' },
      { id: 6, name: 'Hotels and Guest Houses', description: 'Comfortable hotels, guest houses, lodges, and hospitality stays in Debre Birhan', imageUrl: '/images/categories/hotels-guesthouses.jpg' },
      { id: 7, name: 'Printing & Stationery', description: 'Book binding, digital color printing, photocopies, flyers, and business cards', imageUrl: '/images/categories/printing-stationery.svg' },
      { id: 8, name: 'Auto Repair & Garage', description: 'Engine maintenance, tire replacement, brake service, and car bodywork', imageUrl: '/images/categories/auto-repair.svg' }
    ];

    // Seed Businesses (with local static business images)
    const businesses = [
      {
        id: 1,
        owner: users[1],
        category: categories[3],
        name: 'Debre Birhan Tech Solutions',
        description: 'Expert computer maintenance, laptop repairs, network setup, and software installation in Debre Birhan city.',
        phone: '+251911223344',
        address: 'Kebele 02, Near DB University Main Gate',
        imageUrl: '/images/businesses/db-tech-solutions.jpg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-10-15T09:00:00Z',
        averageRating: 4.8,
        reviewCount: 1
      },
      {
        id: 2,
        owner: users[1],
        category: categories[2],
        name: 'Semien Light & Power Works',
        description: 'Licensed electrical & home contractor offering wiring, plumbing, generator maintenance, and circuit breaker installations.',
        phone: '+251911556677',
        address: 'Kebele 04, Next to Commercial Bank of Ethiopia',
        imageUrl: '/images/businesses/semien-light-power.jpg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-10-20T11:30:00Z',
        averageRating: 4.5,
        reviewCount: 1
      },
      {
        id: 3,
        owner: users[1],
        category: categories[0],
        name: 'Abebe Retail & Habesha Mart',
        description: 'One-stop neighborhood retail store offering quality groceries, Ethiopian spices, household essentials, and traditional textiles.',
        phone: '+251912345678',
        address: 'Kebele 05, Tewodros Square',
        imageUrl: '/images/businesses/abebe-retail-mart.jpg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-10-25T10:15:00Z',
        averageRating: 4.7,
        reviewCount: 0
      },
      {
        id: 4,
        owner: users[2],
        category: categories[1],
        name: 'Ena Buna Cafe & Restaurant',
        description: 'Authentic Debre Birhan coffee house and restaurant serving traditional Ethiopian dishes, fresh pastries, and organic jebena buna.',
        phone: '+251922889900',
        address: 'Kebele 03, Main Boulevard',
        imageUrl: '/images/businesses/ena-coffee-bistro.jpg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-11-01T14:15:00Z',
        averageRating: 5.0,
        reviewCount: 1
      },
      {
        id: 5,
        owner: users[2],
        category: categories[5],
        name: 'Debre Birhan Highland Lodge',
        description: 'Peaceful boutique guest house and hotel featuring warm highland hospitality, free Wi-Fi, and scenic valley views.',
        phone: '+251933778899',
        address: 'Kebele 01, Highland View Road',
        imageUrl: '/images/businesses/debre-birhan-lodge.jpg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-11-05T16:00:00Z',
        averageRating: 4.6,
        reviewCount: 0
      },
      {
        id: 6,
        owner: users[2],
        category: categories[6],
        name: 'Taffese Modern Printing Center',
        description: 'High-quality digital color printing, binding, banner printing, and photocopy services for students and businesses.',
        phone: '+251922334455',
        address: 'Kebele 03, Near Taffese Hall',
        imageUrl: '/images/businesses/taffese-printing.svg',
        status: 'APPROVED',
        rejectionReason: null,
        createdAt: '2026-11-10T09:30:00Z',
        averageRating: 5.0,
        reviewCount: 1
      },
      {
        id: 7,
        owner: users[1],
        category: categories[4],
        name: 'Debre Birhan Academic Tutors',
        description: 'Experienced university-level and high school tutors for Natural Science, Maths, English, and IT training.',
        phone: '+251944556677',
        address: 'Kebele 01, City Center Mall, 2nd Floor',
        imageUrl: '/images/businesses/db-academic-tutors.svg',
        status: 'PENDING',
        rejectionReason: null,
        createdAt: '2026-11-25T10:00:00Z',
        averageRating: 0.0,
        reviewCount: 0
      },
      {
        id: 8,
        owner: users[2],
        category: categories[7],
        name: 'Abyssinia Fast Auto Garage',
        description: 'Complete vehicle overhaul, wheel alignment, oil changes, and electrical diagnosis.',
        phone: '+251955667788',
        address: 'Kebele 09, Addis Ababa Exit Road',
        imageUrl: '/images/businesses/abyssinia-garage.svg',
        status: 'REJECTED',
        rejectionReason: 'Please provide a valid trade license registration number in your description.',
        createdAt: '2026-11-20T08:30:00Z',
        averageRating: 0.0,
        reviewCount: 0
      }
    ];

    // Seed Services
    const services = [
      { id: 1, businessId: 1, name: 'Laptop Diagnostic & OS Installation', description: 'Full virus scan, hardware check, Windows/Linux install', priceInfo: '450 ETB' },
      { id: 2, businessId: 1, name: 'Screen & Keyboard Replacement', description: 'High quality OEM replacement parts with warranty', priceInfo: 'From 1,200 ETB' },
      { id: 3, businessId: 1, name: 'Network Cable & Router Setup', description: 'Office and home Wi-Fi configuration and cabling', priceInfo: '800 ETB per setup' },
      { id: 4, businessId: 2, name: 'Home Electrical Wiring', description: 'Complete wiring for newly constructed homes or apartments', priceInfo: 'Negotiable / per room' },
      { id: 5, businessId: 2, name: 'Short Circuit & Fuse Repair', description: 'Emergency response troubleshooting and circuit breaker fixes', priceInfo: '350 ETB' },
      { id: 6, businessId: 3, name: 'Household & Pantry Basket', description: 'Weekly fresh grains, spices, and kitchen staples', priceInfo: 'From 650 ETB' },
      { id: 7, businessId: 3, name: 'Traditional Netela & Fabrics', description: 'Authentic handwoven cotton scarves and Habesha textiles', priceInfo: 'From 1,100 ETB' },
      { id: 8, businessId: 4, name: 'Traditional Jebena Coffee Ceremony', description: 'Freshly roasted highland Arabica served in traditional style', priceInfo: '120 ETB' },
      { id: 9, businessId: 4, name: 'Special Beyaynetu & Tibs Platter', description: 'Fresh daily lunch and dinner specials', priceInfo: '280 ETB' },
      { id: 10, businessId: 5, name: 'Standard Deluxe Room', description: 'Private suite with breakfast, hot shower, and Wi-Fi', priceInfo: '1,800 ETB / night' },
      { id: 11, businessId: 6, name: 'Thesis & Document Binding', description: 'Spiral and hard-cover book binding for university students', priceInfo: '80 ETB per book' },
      { id: 12, businessId: 6, name: 'Color Poster & Banner Printing', description: 'High resolution vinyl and canvas color printouts', priceInfo: '150 ETB / sq meter' }
    ];

    // Seed Reviews
    const reviews = [
      { id: 1, businessId: 1, customer: users[3], rating: 5, comment: 'Debre Birhan Tech Solutions fixed my laptop in 2 hours before my exam! Excellent work.', createdAt: '2026-11-10T10:00:00Z' },
      { id: 2, businessId: 2, customer: users[3], rating: 4, comment: 'Semien Light did clean electrical wiring at my new shop. Very professional.', createdAt: '2026-11-12T11:00:00Z' },
      { id: 3, businessId: 6, customer: users[4], rating: 5, comment: 'Printed my senior graduation research poster here. The color quality was sharp and fast service!', createdAt: '2026-11-15T12:00:00Z' },
      { id: 4, businessId: 4, customer: users[4], rating: 5, comment: 'Best buna and warm atmosphere in Debre Birhan! Highly recommended.', createdAt: '2026-11-18T14:30:00Z' }
    ];

    localStorage.setItem('ebdp_users', JSON.stringify(users));
    localStorage.setItem('ebdp_categories', JSON.stringify(categories));
    localStorage.setItem('ebdp_businesses', JSON.stringify(businesses));
    localStorage.setItem('ebdp_services', JSON.stringify(services));
    localStorage.setItem('ebdp_reviews', JSON.stringify(reviews));
    localStorage.setItem(this.initializedKey, 'true');
  },

  get(table) {
    this.init();
    return JSON.parse(localStorage.getItem('ebdp_' + table) || '[]');
  },

  save(table, data) {
    localStorage.setItem('ebdp_' + table, JSON.stringify(data));
  }
};

localDB.init();

// ============================================================
// SMART API CLIENT
// ============================================================
let serverAvailable = null;

const api = {
  async request(endpoint, options = {}) {
    // If we already know the server is offline or user opened file:// protocol directly
    if (window.location.protocol === 'file:' || serverAvailable === false) {
      return this.handleLocalMock(endpoint, options);
    }

    const defaultHeaders = {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    };

    const config = {
      ...options,
      headers: {
        ...defaultHeaders,
        ...options.headers
      },
      credentials: 'include'
    };

    if (config.body && typeof config.body === 'object' && !(config.body instanceof FormData)) {
      config.body = JSON.stringify(config.body);
    }

    try {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 3000); // 2 second timeout
      config.signal = controller.signal;

      const response = await fetch(`${API_BASE}${endpoint}`, config);
      clearTimeout(timeoutId);
      serverAvailable = true;

      const text = await response.text();
      let data = null;
      try {
        data = text ? JSON.parse(text) : null;
      } catch (err) {
        data = text;
      }

      if (!response.ok) {
        const errorMsg = (data && data.message) || (typeof data === 'string' && data) || `HTTP Error ${response.status}`;
        throw new Error(errorMsg);
      }

      return data;
    } catch (error) {
      // If server is not running or network failed:
      if (error.name === 'AbortError' || error.message.includes('Failed to fetch') || error.message.includes('NetworkError')) {
        console.warn(`[EBDP Info] Spring Boot backend at ${API_BASE} is not running or unreachable. Falling back to local demo storage.`);
        serverAvailable = false;
        this.notifyOfflineMode();
        return this.handleLocalMock(endpoint, options);
      }
      throw error;
    }
  },

  notifyOfflineMode() {
    if (document.getElementById('ebdp-offline-notice')) return;
    const banner = document.createElement('div');
    banner.id = 'ebdp-offline-notice';
    banner.className = 'alert alert-warning alert-dismissible fade show m-0 text-center py-2 border-0 rounded-0 small shadow-sm';
    banner.style.zIndex = '99999';
    banner.innerHTML = `
      <i class="bi bi-info-circle-fill me-1"></i>
      <strong>Instant Demo Mode:</strong> Spring Boot backend is offline. Using local browser storage.
      To connect MySQL, start Spring Boot (run <code>mvn spring-boot:run</code> in <code>ebdp-backend</code>).
      <button type="button" class="btn-close py-2" data-bs-dismiss="alert"></button>
    `;
    document.body.prepend(banner);
  },

  // ============================================================
  // LOCAL MOCK REQUEST HANDLER (Full in-browser backend engine)
  // ============================================================
  handleLocalMock(endpoint, options = {}) {
    const method = options.method || 'GET';
    const body = options.body ? (typeof options.body === 'string' ? JSON.parse(options.body) : options.body) : {};
    const currentUser = JSON.parse(localStorage.getItem('ebdp_user') || 'null');

    // 1. Auth endpoints
    if (endpoint === '/auth/login' && method === 'POST') {
      const users = localDB.get('users');
      const identifier = (body.usernameOrEmail || '').trim().toLowerCase();
      const user = users.find(u => u.username.toLowerCase() === identifier || u.email.toLowerCase() === identifier);

      if (!user) {
        throw new Error('Invalid username/email or password.');
      }
      if (!user.enabled) {
        throw new Error('Your account has been disabled by an administrator.');
      }

      return {
        success: true,
        message: 'Login successful!',
        id: user.id,
        username: user.username,
        email: user.email,
        role: user.role
      };
    }

    if (endpoint === '/auth/register' && method === 'POST') {
      const users = localDB.get('users');
      if (users.some(u => u.username.toLowerCase() === body.username.toLowerCase())) {
        throw new Error(`Username '${body.username}' is already taken.`);
      }
      if (users.some(u => u.email.toLowerCase() === body.email.toLowerCase())) {
        throw new Error(`Email '${body.email}' is already registered.`);
      }

      const newUser = {
        id: Date.now(),
        username: body.username,
        email: body.email,
        role: body.role || 'CUSTOMER',
        enabled: true,
        createdAt: new Date().toISOString()
      };
      users.push(newUser);
      localDB.save('users', users);

      return {
        success: true,
        message: 'Registration successful! You can now log in.',
        id: newUser.id,
        username: newUser.username,
        email: newUser.email,
        role: newUser.role
      };
    }

    if (endpoint === '/auth/me') {
      if (!currentUser) throw new Error('Not authenticated');
      return { success: true, ...currentUser };
    }

    if (endpoint === '/auth/logout') {
      return { success: true, message: 'Logged out successfully.' };
    }

    if (endpoint === '/auth/profile' && method === 'PUT') {
      if (!currentUser) throw new Error('Not authenticated');
      const users = localDB.get('users');
      const idx = users.findIndex(u => u.id === currentUser.id);
      if (idx >= 0) {
        if (body.email) users[idx].email = body.email;
        if (body.phone !== undefined) users[idx].phone = body.phone;
        if (body.profileImage !== undefined) users[idx].profileImage = body.profileImage;
        localDB.save('users', users);
        const updated = { ...currentUser, email: users[idx].email, phone: users[idx].phone || '', profileImage: users[idx].profileImage || '' };
        localStorage.setItem('ebdp_user', JSON.stringify(updated));
        return { success: true, message: 'Profile updated successfully!', ...updated };
      }
      throw new Error('User not found');
    }

    if (endpoint === '/auth/username' && method === 'PUT') {
      if (!currentUser) throw new Error('Not authenticated');
      const users = localDB.get('users');
      const idx = users.findIndex(u => u.id === currentUser.id);
      if (idx < 0) throw new Error('User not found');
      const next = (body.newUsername || '').trim();
      if (!/^[A-Za-z0-9_.-]{3,50}$/.test(next)) throw new Error('Username must be 3-50 characters and use only letters, numbers, dots, underscores, or hyphens.');
      if (users.some((u, i) => i !== idx && u.username.toLowerCase() === next.toLowerCase())) throw new Error('That username is already taken.');
      users[idx].username = next;
      localDB.save('users', users);
      const updated = { ...currentUser, username: next };
      localStorage.setItem('ebdp_user', JSON.stringify(updated));
      return { success: true, message: 'Username updated successfully!', ...updated };
    }

    if (endpoint === '/auth/change-password' && method === 'PUT') {
      if (!currentUser) throw new Error('Not authenticated');
      if (!body.newPassword || body.newPassword.length < 6) {
        throw new Error('New password must be at least 6 characters.');
      }
      return { success: true, message: 'Password updated successfully!' };
    }

    // Platform Settings in local mode
    if (endpoint === '/admin/settings' && method === 'GET') {
      return JSON.parse(localStorage.getItem('ebdp_settings') || JSON.stringify({
        platformName: 'Ethiopian Business Digital Platform (EBDP)',
        city: 'Debre Birhan',
        region: 'Amhara Region, Ethiopia',
        supportEmail: 'support@ebdp.et',
        supportPhone: '+251 11 681 2020',
        requireAdminApproval: true,
        allowDuplicateReviews: false,
        minRating: 1,
        maxRating: 5,
        maintenanceMode: false,
        feeEnabled: false,
        feeType: 'PERCENTAGE',
        feeValue: 0,
        telebirrEnabled: false,
        cbeBirrEnabled: false,
        paymentNotice: 'Payment options will be available after merchant verification.'
      }));
    }

    if (endpoint === '/admin/settings' && method === 'PUT') {
      const current = JSON.parse(localStorage.getItem('ebdp_settings') || '{}');
      const updated = { ...current, ...body };
      localStorage.setItem('ebdp_settings', JSON.stringify(updated));
      return { success: true, message: 'Settings saved successfully!', settings: updated };
    }

    if (endpoint === '/admin/reset-demo' && method === 'POST') {
      localStorage.removeItem('ebdp_mock_initialized_v3');
      localDB.init();
      return { success: true, message: 'Demo data reset to initial state successfully.' };
    }

    // 2. Categories
    if (endpoint === '/categories' && method === 'GET') {
      return localDB.get('categories');
    }

    // 3. Businesses (Public)
    if (endpoint.startsWith('/businesses') && method === 'GET') {
      const businesses = localDB.get('businesses');

      // Specific business details
      const detailMatch = endpoint.match(/^\/businesses\/(\d+)$/);
      if (detailMatch) {
        const id = parseInt(detailMatch[1]);
        const b = businesses.find(item => item.id === id);
        if (!b) throw new Error('Business not found');
        return b;
      }

      // Business services
      const servicesMatch = endpoint.match(/^\/businesses\/(\d+)\/services$/);
      if (servicesMatch) {
        const id = parseInt(servicesMatch[1]);
        const services = localDB.get('services');
        return services.filter(s => s.businessId === id);
      }

      // Business reviews
      const reviewsMatch = endpoint.match(/^\/businesses\/(\d+)\/reviews$/);
      if (reviewsMatch) {
        const id = parseInt(reviewsMatch[1]);
        const reviews = localDB.get('reviews');
        return reviews.filter(r => r.businessId === id);
      }

      // Search & filter
      const url = new URL('http://dummy.com' + endpoint);
      const categoryId = url.searchParams.get('categoryId');
      const query = (url.searchParams.get('query') || '').trim().toLowerCase();

      let list = businesses.filter(b => b.status === 'APPROVED');

      if (categoryId) {
        list = list.filter(b => b.category && b.category.id == categoryId);
      }
      if (query) {
        list = list.filter(b =>
          b.name.toLowerCase().includes(query) ||
          (b.description && b.description.toLowerCase().includes(query)) ||
          (b.address && b.address.toLowerCase().includes(query))
        );
      }
      return list;
    }

    // 4. Customer endpoints
    if (endpoint.startsWith('/customer/businesses/') && endpoint.endsWith('/reviews') && method === 'POST') {
      const bizIdMatch = endpoint.match(/\/customer\/businesses\/(\d+)\/reviews/);
      const businessId = parseInt(bizIdMatch[1]);
      const reviews = localDB.get('reviews');
      const businesses = localDB.get('businesses');

      if (!currentUser || currentUser.role !== 'CUSTOMER') {
        throw new Error('Only registered customers can submit reviews (BR3).');
      }

      if (reviews.some(r => r.businessId === businessId && r.customer && r.customer.id === currentUser.id)) {
        throw new Error('You have already submitted a review for this business (BR3).');
      }

      const newReview = {
        id: Date.now(),
        businessId,
        customer: currentUser,
        rating: body.rating,
        comment: body.comment,
        createdAt: new Date().toISOString()
      };
      reviews.unshift(newReview);
      localDB.save('reviews', reviews);

      // Re-calculate business rating
      const bizReviews = reviews.filter(r => r.businessId === businessId);
      const avg = bizReviews.reduce((sum, r) => sum + r.rating, 0) / bizReviews.length;
      const bIndex = businesses.findIndex(b => b.id === businessId);
      if (bIndex >= 0) {
        businesses[bIndex].averageRating = Math.round(avg * 10) / 10;
        businesses[bIndex].reviewCount = bizReviews.length;
        localDB.save('businesses', businesses);
      }

      return newReview;
    }

    if (endpoint.startsWith('/customer/businesses/') && endpoint.endsWith('/has-reviewed')) {
      const bizIdMatch = endpoint.match(/\/customer\/businesses\/(\d+)\/has-reviewed/);
      const businessId = parseInt(bizIdMatch[1]);
      const reviews = localDB.get('reviews');
      const has = currentUser ? reviews.some(r => r.businessId === businessId && r.customer && r.customer.id === currentUser.id) : false;
      return { hasReviewed: has };
    }

    if (endpoint === '/customer/reviews' && method === 'GET') {
      const reviews = localDB.get('reviews');
      const businesses = localDB.get('businesses');
      const myReviews = reviews.filter(r => r.customer && r.customer.id === (currentUser ? currentUser.id : null));

      // populate business object
      return myReviews.map(r => {
        const b = businesses.find(item => item.id === r.businessId);
        return { ...r, business: b };
      });
    }

    if (endpoint.startsWith('/customer/reviews/') && method === 'DELETE') {
      const revIdMatch = endpoint.match(/\/customer\/reviews\/(\d+)/);
      const reviewId = parseInt(revIdMatch[1]);
      let reviews = localDB.get('reviews');
      reviews = reviews.filter(r => r.id !== reviewId);
      localDB.save('reviews', reviews);
      return { success: true, message: 'Review deleted.' };
    }

    // 5. Owner endpoints
    if (endpoint === '/owner/businesses' && method === 'GET') {
      const businesses = localDB.get('businesses');
      if (!currentUser) return [];
      return businesses.filter(b => b.owner && b.owner.id === currentUser.id);
    }

    if (endpoint === '/owner/businesses' && method === 'POST') {
      const businesses = localDB.get('businesses');
      const categories = localDB.get('categories');
      const category = categories.find(c => c.id == body.categoryId) || categories[0];

      const newBiz = {
        id: Date.now(),
        owner: currentUser,
        category: category,
        name: body.name,
        description: body.description,
        phone: body.phone,
        address: body.address,
        imageUrl: body.imageUrl && body.imageUrl.trim() ? body.imageUrl.trim() : null,
        status: 'PENDING', // BR1
        rejectionReason: null,
        createdAt: new Date().toISOString(),
        averageRating: 0.0,
        reviewCount: 0
      };
      businesses.unshift(newBiz);
      localDB.save('businesses', businesses);
      return newBiz;
    }

    if (endpoint.startsWith('/owner/businesses/') && method === 'PUT') {
      const idMatch = endpoint.match(/\/owner\/businesses\/(\d+)/);
      const id = parseInt(idMatch[1]);
      const businesses = localDB.get('businesses');
      const categories = localDB.get('categories');
      const index = businesses.findIndex(b => b.id === id);

      if (index === -1) throw new Error('Business not found');

      businesses[index].name = body.name;
      businesses[index].phone = body.phone;
      businesses[index].address = body.address;
      businesses[index].description = body.description;
      if (body.imageUrl !== undefined) {
        businesses[index].imageUrl = (body.imageUrl && body.imageUrl.trim()) ? body.imageUrl.trim() : null;
      }
      if (body.categoryId) {
        businesses[index].category = categories.find(c => c.id == body.categoryId) || businesses[index].category;
      }
      // BR8: If was rejected, reset to PENDING
      if (businesses[index].status === 'REJECTED') {
        businesses[index].status = 'PENDING';
        businesses[index].rejectionReason = null;
      }
      localDB.save('businesses', businesses);
      return businesses[index];
    }

    if (endpoint.startsWith('/owner/businesses/') && endpoint.endsWith('/services') && method === 'GET') {
      const idMatch = endpoint.match(/\/owner\/businesses\/(\d+)\/services/);
      const businessId = parseInt(idMatch[1]);
      const services = localDB.get('services');
      return services.filter(s => s.businessId === businessId);
    }

    if (endpoint.startsWith('/owner/businesses/') && endpoint.endsWith('/services') && method === 'POST') {
      const idMatch = endpoint.match(/\/owner\/businesses\/(\d+)\/services/);
      const businessId = parseInt(idMatch[1]);
      const services = localDB.get('services');

      const newSvc = {
        id: Date.now(),
        businessId,
        name: body.name,
        description: body.description,
        priceInfo: body.priceInfo
      };
      services.push(newSvc);
      localDB.save('services', services);
      return newSvc;
    }

    if (endpoint.startsWith('/owner/services/') && method === 'DELETE') {
      const idMatch = endpoint.match(/\/owner\/services\/(\d+)/);
      const serviceId = parseInt(idMatch[1]);
      let services = localDB.get('services');
      services = services.filter(s => s.id !== serviceId);
      localDB.save('services', services);
      return { success: true };
    }

    if (endpoint.startsWith('/owner/businesses/') && endpoint.endsWith('/reviews') && method === 'GET') {
      const idMatch = endpoint.match(/\/owner\/businesses\/(\d+)\/reviews/);
      const businessId = parseInt(idMatch[1]);
      const reviews = localDB.get('reviews');
      return reviews.filter(r => r.businessId === businessId);
    }

    // 6. Admin endpoints
    if (endpoint === '/admin/stats' && method === 'GET') {
      const users = localDB.get('users');
      const businesses = localDB.get('businesses');
      const categories = localDB.get('categories');
      const reviews = localDB.get('reviews');

      return {
        totalUsers: users.length,
        totalBusinesses: businesses.length,
        pendingBusinesses: businesses.filter(b => b.status === 'PENDING').length,
        approvedBusinesses: businesses.filter(b => b.status === 'APPROVED').length,
        rejectedBusinesses: businesses.filter(b => b.status === 'REJECTED').length,
        totalCategories: categories.length,
        totalReviews: reviews.length
      };
    }

    if (endpoint.startsWith('/admin/businesses') && method === 'GET') {
      const url = new URL('http://dummy.com' + endpoint);
      const status = url.searchParams.get('status');
      const businesses = localDB.get('businesses');
      if (status) return businesses.filter(b => b.status === status);
      return businesses;
    }

    if (endpoint.startsWith('/admin/businesses/') && endpoint.endsWith('/approve') && method === 'PUT') {
      const idMatch = endpoint.match(/\/admin\/businesses\/(\d+)\/approve/);
      const id = parseInt(idMatch[1]);
      const businesses = localDB.get('businesses');
      const index = businesses.findIndex(b => b.id === id);
      if (index >= 0) {
        businesses[index].status = 'APPROVED';
        businesses[index].rejectionReason = null;
        localDB.save('businesses', businesses);
        return businesses[index];
      }
      throw new Error('Business not found');
    }

    if (endpoint.startsWith('/admin/businesses/') && endpoint.endsWith('/reject') && method === 'PUT') {
      const idMatch = endpoint.match(/\/admin\/businesses\/(\d+)\/reject/);
      const id = parseInt(idMatch[1]);
      const businesses = localDB.get('businesses');
      const index = businesses.findIndex(b => b.id === id);
      if (index >= 0) {
        businesses[index].status = 'REJECTED';
        businesses[index].rejectionReason = body.reason || 'Not approved by administrator';
        localDB.save('businesses', businesses);
        return businesses[index];
      }
      throw new Error('Business not found');
    }

    if (endpoint === '/admin/users' && method === 'GET') {
      return localDB.get('users');
    }

    if (endpoint.startsWith('/admin/users/') && endpoint.endsWith('/toggle-status') && method === 'PUT') {
      const idMatch = endpoint.match(/\/admin\/users\/(\d+)\/toggle-status/);
      const id = parseInt(idMatch[1]);
      const users = localDB.get('users');
      const index = users.findIndex(u => u.id === id);
      if (index >= 0) {
        if (users[index].username === 'admin') throw new Error('Primary administrator cannot be disabled.');
        users[index].enabled = !users[index].enabled;
        localDB.save('users', users);
        return users[index];
      }
      throw new Error('User not found');
    }

    if (endpoint === '/admin/categories' && method === 'POST') {
      const categories = localDB.get('categories');
      const newCat = {
        id: Date.now(),
        name: body.name,
        description: body.description,
        imageUrl: body.imageUrl && body.imageUrl.trim() ? body.imageUrl.trim() : null
      };
      categories.push(newCat);
      localDB.save('categories', categories);
      return newCat;
    }

    if (endpoint.startsWith('/admin/categories/') && method === 'PUT') {
      const idMatch = endpoint.match(/\/admin\/categories\/(\d+)/);
      const id = parseInt(idMatch[1]);
      const categories = localDB.get('categories');
      const index = categories.findIndex(c => c.id === id);
      if (index >= 0) {
        categories[index].name = body.name;
        categories[index].description = body.description;
        if (body.imageUrl !== undefined) {
          categories[index].imageUrl = (body.imageUrl && body.imageUrl.trim()) ? body.imageUrl.trim() : null;
        }
        localDB.save('categories', categories);
        return categories[index];
      }
      throw new Error('Category not found');
    }

    if (endpoint.startsWith('/admin/categories/') && method === 'DELETE') {
      const idMatch = endpoint.match(/\/admin\/categories\/(\d+)/);
      const id = parseInt(idMatch[1]);
      let categories = localDB.get('categories');
      categories = categories.filter(c => c.id !== id);
      localDB.save('categories', categories);
      return { success: true };
    }

    if (endpoint === '/admin/reports' && method === 'GET') {
      const users = localDB.get('users');
      const businesses = localDB.get('businesses');
      const categories = localDB.get('categories');
      const reviews = localDB.get('reviews');

      const byCat = {};
      categories.forEach(c => {
        byCat[c.name] = businesses.filter(b => b.category && b.category.id === c.id).length;
      });

      return {
        totalUsers: users.length,
        totalCustomers: users.filter(u => u.role === 'CUSTOMER').length,
        totalOwners: users.filter(u => u.role === 'OWNER').length,
        totalAdmins: users.filter(u => u.role === 'ADMIN').length,
        totalBusinesses: businesses.length,
        approvedBusinesses: businesses.filter(b => b.status === 'APPROVED').length,
        pendingBusinesses: businesses.filter(b => b.status === 'PENDING').length,
        rejectedBusinesses: businesses.filter(b => b.status === 'REJECTED').length,
        totalCategories: categories.length,
        totalReviews: reviews.length,
        businessesByCategory: byCat
      };
    }

    return null;
  },

  // Auth wrappers
  auth: {
    register(payload) { return api.request('/auth/register', { method: 'POST', body: payload }); },
    login(payload) { return api.request('/auth/login', { method: 'POST', body: payload }); },
    logout() { return api.request('/auth/logout', { method: 'POST' }); },
    getCurrentUser() { return api.request('/auth/me', { method: 'GET' }); }
  },

  // Categories
  categories: {
    getAll() { return api.request('/categories', { method: 'GET' }); },
    getById(id) { return api.request(`/categories/${id}`, { method: 'GET' }); }
  },

  // Businesses
  businesses: {
    search(params = {}) {
      const query = new URLSearchParams();
      if (params.categoryId) query.append('categoryId', params.categoryId);
      if (params.query) query.append('query', params.query);
      const queryString = query.toString() ? `?${query.toString()}` : '';
      return api.request(`/businesses${queryString}`, { method: 'GET' });
    },
    getById(id) { return api.request(`/businesses/${id}`, { method: 'GET' }); },
    getServices(id) { return api.request(`/businesses/${id}/services`, { method: 'GET' }); },
    getReviews(id) { return api.request(`/businesses/${id}/reviews`, { method: 'GET' }); }
  },

  // Customer
  customer: {
    submitReview(businessId, payload) {
      return api.request(`/customer/businesses/${businessId}/reviews`, { method: 'POST', body: payload });
    },
    getMyReviews() { return api.request('/customer/reviews', { method: 'GET' }); },
    hasReviewed(businessId) { return api.request(`/customer/businesses/${businessId}/has-reviewed`, { method: 'GET' }); },
    deleteReview(reviewId) { return api.request(`/customer/reviews/${reviewId}`, { method: 'DELETE' }); }
  },

  // Owner
  owner: {
    getMyBusinesses() { return api.request('/owner/businesses', { method: 'GET' }); },
    getBusinessById(id) { return api.request(`/owner/businesses/${id}`, { method: 'GET' }); },
    createBusiness(payload) { return api.request('/owner/businesses', { method: 'POST', body: payload }); },
    updateBusiness(id, payload) { return api.request(`/owner/businesses/${id}`, { method: 'PUT', body: payload }); },
    getServices(businessId) { return api.request(`/owner/businesses/${businessId}/services`, { method: 'GET' }); },
    addService(businessId, payload) { return api.request(`/owner/businesses/${businessId}/services`, { method: 'POST', body: payload }); },
    updateService(serviceId, payload) { return api.request(`/owner/services/${serviceId}`, { method: 'PUT', body: payload }); },
    deleteService(serviceId) { return api.request(`/owner/services/${serviceId}`, { method: 'DELETE' }); },
    getReviews(businessId) { return api.request(`/owner/businesses/${businessId}/reviews`, { method: 'GET' }); }
  },

  // User Profile & Settings (Customer, Owner, Admin)
  user: {
    updateProfile(payload) { return api.request('/auth/profile', { method: 'PUT', body: payload }); },
    changePassword(payload) { return api.request('/auth/change-password', { method: 'PUT', body: payload }); }
    updateUsername(payload) { return api.request('/auth/username', { method: 'PUT', body: payload }); }
  },

  // Admin
  admin: {
    getStats() { return api.request('/admin/stats', { method: 'GET' }); },
    getUsers() { return api.request('/admin/users', { method: 'GET' }); },
    toggleUserStatus(userId) { return api.request(`/admin/users/${userId}/toggle-status`, { method: 'PUT' }); },
    getBusinesses(status = null) {
      const q = status ? `?status=${status}` : '';
      return api.request(`/admin/businesses${q}`, { method: 'GET' });
    },
    approveBusiness(id) { return api.request(`/admin/businesses/${id}/approve`, { method: 'PUT' }); },
    rejectBusiness(id, reason) { return api.request(`/admin/businesses/${id}/reject`, { method: 'PUT', body: { reason } }); },
    addCategory(payload) { return api.request('/admin/categories', { method: 'POST', body: payload }); },
    updateCategory(id, payload) { return api.request(`/admin/categories/${id}`, { method: 'PUT', body: payload }); },
    deleteCategory(id) { return api.request(`/admin/categories/${id}`, { method: 'DELETE' }); },
    getReports() { return api.request('/admin/reports', { method: 'GET' }); },
    getSettings() { return api.request('/admin/settings', { method: 'GET' }); },
    updateSettings(payload) { return api.request('/admin/settings', { method: 'PUT', body: payload }); },
    resetDemoData() { return api.request('/admin/reset-demo', { method: 'POST' }); }
  }
};
