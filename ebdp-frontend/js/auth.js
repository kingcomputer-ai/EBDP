/**
 * Ethiopian Business Digital Platform (EBDP)
 * Auth & Session Management Module
 */

const auth = {
  // Store user profile in localStorage for quick UI render, verified against backend
  getUser() {
    const userStr = localStorage.getItem('ebdp_user');
    try {
      return userStr ? JSON.parse(userStr) : null;
    } catch (e) {
      return null;
    }
  },

  setUser(user) {
    if (user) {
      localStorage.setItem('ebdp_user', JSON.stringify(user));
    } else {
      localStorage.removeItem('ebdp_user');
    }
    this.updateNavbar();
  },

  isLoggedIn() {
    return this.getUser() !== null;
  },

  hasRole(role) {
    const user = this.getUser();
    return user && user.role === role;
  },

  async checkSession() {
    try {
      const data = await api.auth.getCurrentUser();
      if (data && data.success) {
        this.setUser({
          id: data.id,
          username: data.username,
          email: data.email,
          phone: data.phone || '',
          profileImage: data.profileImage || '',
          role: data.role
        });
        return data;
      }
    } catch (err) {
      // Session expired or unauthenticated
      this.setUser(null);
    }
    return null;
  },

  async login(usernameOrEmail, password) {
    const response = await api.auth.login({ usernameOrEmail, password });
    if (response && response.success) {
      this.setUser({
        id: response.id,
        username: response.username,
        email: response.email,
        phone: response.phone || '',
        profileImage: response.profileImage || '',
        role: response.role
      });
      return response;
    }
    throw new Error(response.message || 'Login failed');
  },

  async logout() {
    try {
      await api.auth.logout();
    } catch (e) {
      console.warn('Logout error from server:', e);
    } finally {
      this.setUser(null);
      window.location.href = window.location.pathname.includes('/pages/') ? '../index.html' : 'index.html';
    }
  },

  // Role-based page access protection
  requireRole(allowedRoles, redirectUrl = 'login.html') {
    const user = this.getUser();
    const isPagesSubdir = window.location.pathname.includes('/pages/');
    const targetRedirect = isPagesSubdir ? redirectUrl : `pages/${redirectUrl}`;

    if (!user) {
      window.location.href = targetRedirect;
      return false;
    }

    const roles = Array.isArray(allowedRoles) ? allowedRoles : [allowedRoles];
    if (!roles.includes(user.role)) {
      alert('Access Denied: You do not have permissions for this page.');
      window.location.href = isPagesSubdir ? '../index.html' : 'index.html';
      return false;
    }
    return true;
  },

  // Dynamically update the navbar items based on user role
  updateNavbar() {
    const navAuthContainer = document.getElementById('navbar-auth-section');
    if (!navAuthContainer) return;

    const user = this.getUser();
    const isSubdir = window.location.pathname.includes('/pages/');
    const prefix = isSubdir ? '' : 'pages/';
    const homePrefix = isSubdir ? '../index.html' : 'index.html';

    if (user) {
      let dashboardLink = '#';
      let dashboardLabel = 'Dashboard';
      let badgeClass = 'bg-secondary';

      if (user.role === 'ADMIN') {
        dashboardLink = `${prefix}admin-dashboard.html`;
        dashboardLabel = 'Admin Panel';
        badgeClass = 'bg-danger';
      } else if (user.role === 'OWNER') {
        dashboardLink = `${prefix}owner-dashboard.html`;
        dashboardLabel = 'Owner Dashboard';
        badgeClass = 'bg-warning text-dark';
      } else {
        dashboardLink = `${prefix}customer-dashboard.html`;
        dashboardLabel = 'My Activity';
        badgeClass = 'bg-info text-dark';
      }

      navAuthContainer.innerHTML = `
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle d-flex align-items-center gap-2" href="#" id="userMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            <i class="bi bi-person-circle fs-5 text-primary"></i>
            <span class="fw-semibold">${utils.escapeHtml(user.username)}</span>
            <span class="badge ${badgeClass}" style="font-size: 0.65rem;">${utils.escapeHtml(user.role)}</span>
          </a>
          <ul class="dropdown-menu dropdown-menu-end shadow border-0" aria-labelledby="userMenu">
            <li><h6 class="dropdown-header">${utils.escapeHtml(user.email)}</h6></li>
            <li><a class="dropdown-item" href="${dashboardLink}"><i class="bi bi-speedometer2 me-2 text-primary"></i>${dashboardLabel}</a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item text-danger" href="javascript:void(0)" onclick="auth.logout()"><i class="bi bi-box-arrow-right me-2"></i>Logout</a></li>
          </ul>
        </li>
      `;
    } else {
      navAuthContainer.innerHTML = `
        <li class="nav-item">
          <a class="nav-link" href="${prefix}login.html"><i class="bi bi-box-arrow-in-right me-1"></i> Login</a>
        </li>
        <li class="nav-item">
          <a class="btn btn-primary btn-sm fw-bold ms-lg-2 px-3 py-2" href="${prefix}register.html">
            <i class="bi bi-person-plus me-1"></i> Register
          </a>
        </li>
      `;
    }
  }
};

// Check session on page load
document.addEventListener('DOMContentLoaded', () => {
  auth.updateNavbar();
  auth.checkSession().then(() => auth.updateNavbar());
});
