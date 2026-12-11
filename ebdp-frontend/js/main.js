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
  },

  // Compress account profile photos before sending them to the API.
  async compressProfileImage(file) {
    if (!file || !file.type || !/^image\/(jpeg|png|webp)$/.test(file.type)) {
      throw new Error('Choose a JPG, PNG, or WEBP image.');
    }
    if (file.size > 5 * 1024 * 1024) throw new Error('Choose an image smaller than 5 MB.');
    const dataUrl = await new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(reader.result);
      reader.onerror = () => reject(new Error('Could not read the selected image.'));
      reader.readAsDataURL(file);
    });
    const image = await new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => resolve(img);
      img.onerror = () => reject(new Error('The selected file is not a readable image.'));
      img.src = dataUrl;
    });
    const side = 320;
    const scale = Math.min(side / image.width, side / image.height);
    const width = Math.max(1, Math.round(image.width * scale));
    const height = Math.max(1, Math.round(image.height * scale));
    const canvas = document.createElement('canvas');
    canvas.width = side;
    canvas.height = side;
    const context = canvas.getContext('2d');
    const offsetX = Math.round((side - width) / 2);
    const offsetY = Math.round((side - height) / 2);
    context.fillStyle = '#ffffff';
    context.fillRect(0, 0, side, side);
    context.drawImage(image, offsetX, offsetY, width, height);
    let compressed = canvas.toDataURL('image/jpeg', 0.76);
    if (compressed.length > 340000) compressed = canvas.toDataURL('image/jpeg', 0.55);
    if (compressed.length > 350000) throw new Error('Image is too detailed. Please choose a smaller image.');
    return compressed;
  },

  setProfileAvatar(imageElement, iconElement, imageData) {
    if (!imageElement || !iconElement) return;
    if (imageData && String(imageData).startsWith('data:image/')) {
      imageElement.src = imageData;
      imageElement.classList.remove('d-none');
      iconElement.classList.add('d-none');
    } else {
      imageElement.removeAttribute('src');
      imageElement.classList.add('d-none');
      iconElement.classList.remove('d-none');
    }
  },

  // Debounce helper to avoid unnecessary API calls while typing
  debounce(fn, delay = 250) {
    let timer = null;
    return function (...args) {
      clearTimeout(timer);
      timer = setTimeout(() => fn.apply(this, args), delay);
    };
  },

  // Extract clean location label (e.g. Kebele 02 or street area) from address
  extractLocationLabel(address) {
    if (!address) return '';
    const trimmed = String(address).trim();
    const kebeleMatch = trimmed.match(/Kebele\s*\d+/i);
    if (kebeleMatch) {
      return kebeleMatch[0].replace(/\s+/g, ' ').replace(/^k/i, 'K');
    }
    const firstPart = trimmed.split(',')[0].trim();
    return firstPart.length > 28 ? firstPart.slice(0, 28) + '...' : firstPart;
  },

  // Reusable Dynamic Business Card Component
  renderBusinessCard(b, options = {}) {
    const isSubdir = window.location.pathname.includes('/pages/');
    const detailUrl = `${isSubdir ? '' : 'pages/'}business-details.html?id=${b.id}`;
    const catFallback = b.category ? b.category.imageUrl : null;
    const imgSrc = this.getImageSrc(b.imageUrl, catFallback);
    const colClass = options.colClass || 'col-md-6 col-lg-4';
    const tagBadge = options.tagBadge || '';
    const reviewCount = b.reviewCount || 0;
    const reviewLabel = reviewCount === 1 ? '1 review' : `${reviewCount} reviews`;

    return `
      <div class="${colClass} fade-in-up">
        <div class="card h-100 card-ebdp clickable-card"
             data-href="${detailUrl}"
             role="link"
             tabindex="0"
             aria-label="View details for ${this.escapeHtml(b.name)}">
          <div class="business-card-img-wrapper">
            <img src="${imgSrc}"
                 class="business-card-img"
                 alt="${this.escapeHtml(b.name)}"
                 loading="lazy"
                 onerror="this.onerror=null;this.src=utils.getFallbackSrc()">
            <span class="business-card-category-badge">
              <i class="bi bi-tag-fill me-1"></i>${this.escapeHtml(b.category ? b.category.name : 'Service')}
            </span>
            ${tagBadge ? `<span class="business-card-status-badge badge ${tagBadge.cls} shadow-sm">${tagBadge.text}</span>` : ''}
          </div>
          <div class="card-body d-flex flex-column">
            <div class="d-flex justify-content-between align-items-center mb-2 gap-2">
              <span class="badge badge-verified-green">
                <i class="bi bi-patch-check-fill me-1"></i>Verified
              </span>
              <div class="text-end small">
                ${this.renderStars(b.averageRating)}
                <span class="text-muted ms-1">(${reviewLabel})</span>
              </div>
            </div>
            <h5 class="card-title fw-bold text-dark mb-1">${this.escapeHtml(b.name)}</h5>
            <p class="card-text text-muted small line-clamp-2 flex-grow-1 mb-0">
              ${this.escapeHtml(b.description || 'Professional local services in Debre Birhan.')}
            </p>

            <div class="border-top pt-3 mt-3">
              <div class="small text-muted mb-1 text-truncate">
                <i class="bi bi-geo-alt-fill text-danger me-1"></i> ${this.escapeHtml(b.address || 'Debre Birhan')}
              </div>
              <div class="small text-muted mb-3">
                <i class="bi bi-telephone-fill text-primary me-1"></i> ${this.escapeHtml(b.phone || 'Available on request')}
              </div>
              <a href="${detailUrl}" class="btn btn-outline-primary btn-sm w-100 fw-semibold">
                View Profile &amp; Services <i class="bi bi-arrow-right ms-1"></i>
              </a>
            </div>
          </div>
        </div>
      </div>
    `;
  },

  // Bind click & keyboard navigation on .clickable-card elements
  initClickableCards(container) {
    if (!container) return;
    container.querySelectorAll('.clickable-card[data-href]').forEach(card => {
      card.addEventListener('click', (e) => {
        if (e.target.closest('a, button')) return;
        window.location.href = card.getAttribute('data-href');
      });
      card.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          window.location.href = card.getAttribute('data-href');
        }
      });
    });
  }
};
