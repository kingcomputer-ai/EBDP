// ============================================================================
// EBDP Dynamic Frontend Interactions
// ============================================================================

document.addEventListener("DOMContentLoaded", () => {
    initNotificationBadge();
    initServiceModeToggle();
    initEstimateCalculator();
    initLiveTechnicianSearch();
    initRegisterRoleToggle();
    initHomeCategoryFilter();
    initRequestCategoryPreview();
});

/**
 * Polls unread notification count for logged-in users.
 */
function initNotificationBadge() {
    const badge = document.getElementById("navUnreadBadge");
    if (!badge) return;

    const refreshCount = () => {
        fetch("/api/notifications/unread-count")
            .then(res => res.ok ? res.json() : null)
            .then(data => {
                if (!data) return;
                if (data.unreadCount > 0) {
                    badge.textContent = data.unreadCount;
                    badge.classList.remove("d-none");
                } else {
                    badge.classList.add("d-none");
                }
            })
            .catch(() => {});
    };

    refreshCount();
    setInterval(refreshCount, 30000);
}

/**
 * Dynamically shows/hides Home Service location vs Workshop selection
 * on the Repair Request creation form.
 */
function initServiceModeToggle() {
    const modeRadios = document.querySelectorAll('input[name="serviceMode"]');
    const homeGroup = document.getElementById("homeLocationGroup");
    const workshopGroup = document.getElementById("workshopSelectGroup");
    const homeInput = document.getElementById("serviceLocation");
    const workshopSelect = document.getElementById("selectedWorkshopTechnicianId");
    const techSelect = document.getElementById("technicianId");

    if (!modeRadios.length || !homeGroup || !workshopGroup) return;

    const updateVisibility = () => {
        const selected = document.querySelector('input[name="serviceMode"]:checked');
        const mode = selected ? selected.value : "";

        if (mode === "HOME_SERVICE") {
            homeGroup.classList.remove("d-none");
            workshopGroup.classList.add("d-none");
            if (homeInput) homeInput.required = true;
            if (workshopSelect) workshopSelect.required = false;
        } else if (mode === "WORKSHOP_SERVICE") {
            homeGroup.classList.add("d-none");
            workshopGroup.classList.remove("d-none");
            if (homeInput) homeInput.required = false;
            if (workshopSelect) {
                workshopSelect.required = true;
                if (techSelect && techSelect.value && !workshopSelect.value) {
                    workshopSelect.value = techSelect.value;
                }
            }
        }
    };

    modeRadios.forEach(r => r.addEventListener("change", updateVisibility));
    if (techSelect && workshopSelect) {
        techSelect.addEventListener("change", () => {
            if (techSelect.value) {
                workshopSelect.value = techSelect.value;
            }
        });
    }
    updateVisibility();
}

/**
 * Live-calculates Labor + Parts = Total Cost on the technician estimate form.
 */
function initEstimateCalculator() {
    const laborInput = document.getElementById("laborCost");
    const partsInput = document.getElementById("partsCost");
    const travelInput = document.getElementById("travelFee");
    const otherInput = document.getElementById("otherCharges");
    const totalPreview = document.getElementById("totalCostPreview");
    if (!laborInput || !partsInput || !totalPreview) return;

    const updateTotal = () => {
        const labor = parseFloat(laborInput.value) || 0;
        const parts = parseFloat(partsInput.value) || 0;
        const travel = travelInput ? (parseFloat(travelInput.value) || 0) : 0;
        const other = otherInput ? (parseFloat(otherInput.value) || 0) : 0;
        totalPreview.textContent = "ETB " + (labor + parts + travel + other).toFixed(2);
    };

    laborInput.addEventListener("input", updateTotal);
    partsInput.addEventListener("input", updateTotal);
    if (travelInput) travelInput.addEventListener("input", updateTotal);
    if (otherInput) otherInput.addEventListener("input", updateTotal);
    updateTotal();
}

/**
 * Live AJAX filtering on the Public Technicians page without full page reload.
 */
function initLiveTechnicianSearch() {
    const keywordInput = document.getElementById("liveSearchKeyword");
    const categorySelect = document.getElementById("liveSearchCategory");
    const minRatingSelect = document.getElementById("liveSearchMinRating");
    const sortSelect = document.getElementById("liveSearchSort");
    const grid = document.getElementById("techniciansGrid");
    if (!keywordInput || !categorySelect || !grid) return;

    let debounceTimer;
    const runSearch = () => {
        const params = new URLSearchParams();
        if (categorySelect.value) params.append("categoryId", categorySelect.value);
        if (keywordInput.value.trim()) params.append("keyword", keywordInput.value.trim());
        if (minRatingSelect && minRatingSelect.value) params.append("minRating", minRatingSelect.value);
        if (sortSelect && sortSelect.value) params.append("sort", sortSelect.value);

        fetch("/api/public/technicians?" + params.toString())
            .then(res => res.json())
            .then(items => renderTechnicianCards(grid, items))
            .catch(() => {});
    };

    keywordInput.addEventListener("input", () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(runSearch, 250);
    });
    categorySelect.addEventListener("change", runSearch);
    if (minRatingSelect) minRatingSelect.addEventListener("change", runSearch);
    if (sortSelect) sortSelect.addEventListener("change", runSearch);
}

function renderTechnicianCards(container, items) {
    if (!items.length) {
        container.innerHTML = `
            <div class="col-12">
                <div class="alert alert-info mb-0">
                    <i class="bi bi-info-circle me-2"></i>No verified technicians match your search criteria.
                </div>
            </div>`;
        return;
    }

    container.innerHTML = items.map(t => {
        const badges = (t.specialties || [])
            .map(s => `<span class="badge bg-light text-dark border me-1 mb-1">${escapeHtml(s)}</span>`)
            .join("");
        const ratingText = t.rating > 0 ? `${t.rating} / 5.0` : "New";
        return `
            <div class="col-md-6 col-lg-4">
                <div class="card ebdp-card ebdp-card-hover h-100">
                    <div class="card-body d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <h5 class="card-title fw-bold mb-0">${escapeHtml(t.fullName)}</h5>
                                <small class="text-muted">${escapeHtml(t.workshopName || "Mobile Technician")}</small>
                            </div>
                            <span class="badge bg-success"><i class="bi bi-patch-check-fill me-1"></i>Verified</span>
                        </div>
                        <p class="small text-muted mb-2"><i class="bi bi-geo-alt me-1"></i>${escapeHtml(t.serviceArea || "Debre Berhan")}</p>
                        <div class="mb-3">${badges}</div>
                        <div class="mt-auto d-flex justify-content-between align-items-center pt-2 border-top">
                            <span class="small fw-semibold text-warning"><i class="bi bi-star-fill me-1"></i>${ratingText}</span>
                            <a href="/technicians/${t.id}" class="btn btn-sm btn-ebdp">View &amp; Book</a>
                        </div>
                    </div>
                </div>
            </div>`;
    }).join("");
}

/**
 * Toggles workshop fields on the public registration page when TECHNICIAN is selected.
 */
function initRegisterRoleToggle() {
    const roleSelect = document.getElementById("accountType");
    const techFields = document.getElementById("technicianExtraFields");
    const customerFields = document.getElementById("customerExtraFields");
    if (!roleSelect || !techFields || !customerFields) return;

    const toggle = () => {
        if (roleSelect.value === "TECHNICIAN") {
            techFields.classList.remove("d-none");
            customerFields.classList.add("d-none");
        } else {
            techFields.classList.add("d-none");
            customerFields.classList.remove("d-none");
        }
    };
    roleSelect.addEventListener("change", toggle);
    toggle();
}

/**
 * Quick demo credential helper on the login page.
 */
function fillDemoLogin(email, password) {
    const emailInput = document.getElementById("username");
    const passInput = document.getElementById("password");
    if (emailInput && passInput) {
        emailInput.value = email;
        passInput.value = password;
    }
}

function escapeHtml(str) {
    const div = document.createElement("div");
    div.textContent = str || "";
    return div.innerHTML;
}

/**
 * Dynamically filters the 9 repair category cards on the Home page as the user types.
 */
function initHomeCategoryFilter() {
    const input = document.getElementById("homeCategoryFilter");
    const cards = document.querySelectorAll(".home-category-item");
    if (!input || !cards.length) return;

    const applyFilter = () => {
        const q = input.value.trim().toLowerCase();
        cards.forEach(card => {
            const text = card.getAttribute("data-category-text") || "";
            card.classList.toggle("d-none", q !== "" && !text.toLowerCase().includes(q));
        });
    };
    input.addEventListener("input", applyFilter);
    input.addEventListener("search", applyFilter);
}

/**
 * Shows a live visual preview card with the selected category's generated image
 * on the New Repair Request form.
 */
function initRequestCategoryPreview() {
    const select = document.getElementById("categoryId");
    const preview = document.getElementById("categoryImagePreview");
    const previewImg = document.getElementById("categoryPreviewImg");
    const previewTitle = document.getElementById("categoryPreviewTitle");
    const previewDesc = document.getElementById("categoryPreviewDesc");
    if (!select || !preview) return;

    const updatePreview = () => {
        const option = select.options[select.selectedIndex];
        const imgUrl = option ? option.getAttribute("data-image") : "";
        const desc = option ? option.getAttribute("data-desc") : "";
        if (select.value && imgUrl) {
            previewImg.src = imgUrl;
            previewTitle.textContent = option.text;
            previewDesc.textContent = desc || "";
            preview.classList.remove("d-none");
        } else {
            preview.classList.add("d-none");
        }
    };

    select.addEventListener("change", updatePreview);
    updatePreview();
}

function markNotificationRead(id, btn) {
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute("content");
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute("content");
    const headers = {};
    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }
    fetch(`/api/notifications/${id}/read`, { method: "POST", headers })
        .then(res => {
            if (res.ok) {
                const row = btn.closest(".notification-item");
                if (row) row.classList.remove("bg-light");
                btn.remove();
                const badge = document.getElementById("navUnreadBadge");
                if (badge) {
                    const current = parseInt(badge.textContent || "0", 10);
                    if (current > 1) {
                        badge.textContent = String(current - 1);
                    } else {
                        badge.classList.add("d-none");
                    }
                }
            }
        })
        .catch(() => {});
}
