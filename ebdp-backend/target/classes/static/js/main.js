/**
 * Ethiopian Business Digital Platform (EBDP)
 * Main Utility Functions
 */

const utils = {
  // Toast Notification helper
  showToast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      document.body.appendChild(container);
    }

    const toastId = 'toast-' + Date.now();
    const bgClass = type === 'success' ? 'bg-success text-white' :
                    type === 'danger' || type === 'error' ? 'bg-danger text-white' :
                    type === 'warning' ? 'bg-warning text-dark' : 'bg-primary text-white';

    const icon = type === 'success' ? 'bi-check-circle-fill' :
                 type === 'warning' ? 'bi-exclamation-triangle-fill' :
                 type === 'info' ? 'bi-info-circle-fill' : 'bi-x-circle-fill';

    const toastHtml = `
      <div id="${toastId}" class="toast align-items-center ${bgClass} border-0 shadow-lg mb-2" role="alert" aria-live="assertive" aria-atomic="true">
        <div class="d-flex">
          <div class="toast-body d-flex align-items-center gap-2">
            <i class="bi ${icon} fs-5"></i>
            <div>${message}</div>
          </div>
          <button type="button" class="btn-close ${type === 'warning' ? '' : 'btn-close-white'} me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
      </div>
    `;

    container.insertAdjacentHTML('beforeend', toastHtml);
    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, { delay: 4000 });
    toast.show();

    toastElement.addEventListener('hidden.bs.toast', () => {
      toastElement.remove();
    });
  },

  // Star Ratings HTML Generator
  renderStars(rating) {
    const r = Math.round((rating || 0) * 10) / 10;
    const fullStars = Math.floor(r);
    const hasHalfStar = (r - fullStars) >= 0.5;
    let starsHtml = '<span class="star-rating">';

    for (let i = 1; i <= 5; i++) {
      if (i <= fullStars) {
        starsHtml += '<i class="bi bi-star-fill text-warning"></i>';
      } else if (i === fullStars + 1 && hasHalfStar) {
        starsHtml += '<i class="bi bi-star-half text-warning"></i>';
      } else {
        starsHtml += '<i class="bi bi-star text-muted"></i>';
      }
    }

    starsHtml += ` <strong class="ms-1 text-dark">${r > 0 ? r.toFixed(1) : 'New'}</strong></span>`;
    return starsHtml;
  },

  // Format timestamp
  formatDate(dateStr) {
    if (!dateStr) return 'N/A';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  },

  // Escape HTML to prevent XSS
  escapeHtml(str) {
    if (!str) return '';
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#039;');
  },

  // Get URL Query Parameter
  getQueryParam(param) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
  },

  // Get fallback image path relative to current page
  getFallbackSrc() {
    return window.location.pathname.includes('/pages/') ? '../images/fallback.svg' : 'images/fallback.svg';
  },

  // Resolve image URL safely for both root & /pages/ and both file:// and Spring Boot server
  getImageSrc(url, categoryFallback = null) {
    const isSubdir = window.location.pathname.includes('/pages/');
    const prefix = isSubdir ? '../' : '';
    const fallback = categoryFallback ? this.getImageSrc(categoryFallback) : this.getFallbackSrc();

    if (!url || typeof url !== 'string' || url.trim() === '') {
      return fallback;
    }
    const trimmed = url.trim();
    if (trimmed.startsWith('data:image/') || trimmed.startsWith('http://') || trimmed.startsWith('https://')) {
      return trimmed;
    }
    if (trimmed.startsWith('../images/')) {
      return isSubdir ? trimmed : trimmed.replace('../', '');
    }
    if (trimmed.startsWith('/images/')) {
      return isSubdir ? `..${trimmed}` : trimmed.substring(1);
    }
    if (trimmed.startsWith('images/')) {
      return `${prefix}${trimmed}`;
    }
    return trimmed;
  }
};
