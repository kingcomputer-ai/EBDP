// ============================================================================
// EBDP Shared Component Renderer & Interactive Page Logic (Pure Vanilla JS)
// ============================================================================

(function () {
    const isSubPage = window.location.pathname.includes("/pages/");
    const rootPrefix = isSubPage ? "../" : "";
    const pagesPrefix = isSubPage ? "" : "pages/";

    const CATEGORIES = [
        { id: 1, key: "cat_computer", name: "Computer and Laptop Repair", img: "assets/images/cat-computer.jpg", desc: "Diagnostics, OS setup, screen & keyboard replacement." },
        { id: 2, key: "cat_phone", name: "Mobile Phone Repair", img: "assets/images/cat-phone.jpg", desc: "Screen, battery, charging port & software repair." },
        { id: 3, key: "cat_tv", name: "Television and Electronics Repair", img: "assets/images/cat-tv.jpg", desc: "Smart TVs, power boards & audio troubleshooting." },
        { id: 4, key: "cat_appliance", name: "Refrigerator and Washing Machine Repair", img: "assets/images/cat-appliance.jpg", desc: "Cooling systems, compressors & washer servicing." },
        { id: 5, key: "cat_electrical", name: "Electrical Repair", img: "assets/images/cat-electrical.svg", desc: "Home wiring, circuit breakers & lighting." },
        { id: 6, key: "cat_plumbing", name: "Plumbing Repair", img: "assets/images/cat-plumbing.jpg", desc: "Pipe leaks, water heaters & drainage repair." },
        { id: 7, key: "cat_vehicle", name: "Vehicle and Motorcycle Repair", img: "assets/images/cat-vehicle.jpg", desc: "Engine diagnostics, brakes & mechanical service." },
        { id: 8, key: "cat_furniture", name: "Furniture Repair", img: "assets/images/cat-furniture.svg", desc: "Woodwork restoration, hinges & upholstery." },
        { id: 9, key: "cat_other", name: "Other Repair Services", img: "assets/images/cat-other.svg", desc: "General technical maintenance & local repairs." }
    ];

    function renderSharedLayout() {
        const headerSlot = document.getElementById("ebdpHeader");
        const footerSlot = document.getElementById("ebdpFooter");

        if (headerSlot) {
            headerSlot.innerHTML = `
            <header class="site-header">
                <nav class="container navbar">
                    <div style="display:flex;align-items:center;gap:0.6rem;">
                        <button type="button" class="nav-btn" id="openCatDrawerBtn" aria-label="Categories">☰</button>
                        <a class="brand" href="${rootPrefix}index.html">
                            <img src="${rootPrefix}assets/images/logo.svg" alt="EBDP Smart Repair Logo">
                            <span data-i18n="brand">EBDP Smart Repair</span>
                        </a>
                    </div>
                    <ul class="nav-links" id="ebdpMobileNav">
                        <li><button type="button" class="nav-btn" id="openCatDrawerBtn2" data-i18n="nav_categories">All Categories</button></li>
                        <li><a href="${rootPrefix}index.html" data-i18n="nav_home">Home</a></li>
                        <li><a href="${pagesPrefix}services.html" data-i18n="nav_services">Services</a></li>
                        <li><a href="${pagesPrefix}technicians.html" data-i18n="nav_technicians">Find Technicians</a></li>
                        <li><a href="${pagesPrefix}about.html" data-i18n="nav_about">About Us</a></li>
                        <li><a href="${pagesPrefix}contact.html" data-i18n="nav_contact">Contact</a></li>
                    </ul>
                    <div class="nav-actions">
                        <select id="ebdpLangSelect" class="lang-select" aria-label="Language">
                            <option value="en">EN</option>
                            <option value="am">አማርኛ</option>
                            <option value="om">Afaan Oromoo</option>
                        </select>
                        <a href="${pagesPrefix}login.html" class="btn btn-sm btn-light" data-i18n="nav_login">Login</a>
                        <a href="${pagesPrefix}register.html" class="btn btn-sm btn-navy" data-i18n="nav_register">Register</a>
                        <button type="button" class="mobile-menu-btn" id="ebdpMobileMenuBtn">☰</button>
                    </div>
                </nav>
            </header>
            <div class="drawer-backdrop" id="drawerBackdrop"></div>
            <aside class="category-drawer" id="categoryDrawer" aria-hidden="true">
                <div class="drawer-header">
                    <span data-i18n="nav_categories">All Categories</span>
                    <button type="button" id="closeDrawerBtn" class="nav-btn" style="font-size:1.1rem;">✕</button>
                </div>
                <div class="drawer-body">
                    ${CATEGORIES.map(c => `
                        <a class="drawer-item" href="${pagesPrefix}technicians.html?categoryId=${c.id}">
                            <span data-i18n="${c.key}">${c.name}</span>
                            <span>→</span>
                        </a>
                    `).join("")}
                </div>
            </aside>`;
        }

        if (footerSlot) {
            footerSlot.innerHTML = `
            <footer class="site-footer">
                <div class="container">
                    <div class="footer-grid">
                        <div>
                            <h4 data-i18n="brand">EBDP Smart Repair</h4>
                            <p style="font-size:0.88rem;margin:0;" data-i18n="footer_about">
                                Ethiopian Business Digital Platform connecting Debre Berhan residents with verified local repair technicians.
                            </p>
                        </div>
                        <div>
                            <h4 data-i18n="footer_links">Quick Links</h4>
                            <ul>
                                <li><a href="${rootPrefix}index.html" data-i18n="nav_home">Home</a></li>
                                <li><a href="${pagesPrefix}technicians.html" data-i18n="nav_technicians">Find Technicians</a></li>
                                <li><a href="${pagesPrefix}about.html" data-i18n="nav_about">About Us</a></li>
                                <li><a href="${pagesPrefix}contact.html" data-i18n="nav_contact">Contact</a></li>
                            </ul>
                        </div>
                        <div>
                            <h4 data-i18n="footer_services">Popular Services</h4>
                            <ul>
                                <li><a href="${pagesPrefix}categories.html" data-i18n="cat_computer">Computer and Laptop Repair</a></li>
                                <li><a href="${pagesPrefix}categories.html" data-i18n="cat_phone">Mobile Phone Repair</a></li>
                                <li><a href="${pagesPrefix}categories.html" data-i18n="cat_electrical">Electrical Repair</a></li>
                                <li><a href="${pagesPrefix}categories.html" data-i18n="cat_plumbing">Plumbing Repair</a></li>
                            </ul>
                        </div>
                        <div>
                            <h4 data-i18n="footer_contact">Contact Info</h4>
                            <p style="font-size:0.88rem;margin:0 0 0.35rem;">Debre Berhan, Ethiopia</p>
                            <p style="font-size:0.88rem;margin:0 0 0.35rem;">support@ebdp.et</p>
                            <p style="font-size:0.88rem;margin:0;">+251 11 681 0001</p>
                        </div>
                    </div>
                    <div class="footer-bottom">
                        <span data-i18n="footer_copy">© 2026 EBDP — Debre Berhan Smart Repair Service Management System.</span>
                        <span>HTML5 • CSS3 • Vanilla JS</span>
                    </div>
                </div>
            </footer>`;
        }
    }

    function bindNavigationEvents() {
        const langSelect = document.getElementById("ebdpLangSelect");
        if (langSelect && window.EbdpI18n) {
            langSelect.value = window.EbdpI18n.getCurrentLanguage();
            langSelect.addEventListener("change", (e) => window.EbdpI18n.setLanguage(e.target.value));
        }

        const mobileBtn = document.getElementById("ebdpMobileMenuBtn");
        const navLinks = document.getElementById("ebdpMobileNav");
        if (mobileBtn && navLinks) {
            mobileBtn.addEventListener("click", () => navLinks.classList.toggle("open"));
        }

        const drawer = document.getElementById("categoryDrawer");
        const backdrop = document.getElementById("drawerBackdrop");
        const openBtns = [document.getElementById("openCatDrawerBtn"), document.getElementById("openCatDrawerBtn2")];
        const closeBtn = document.getElementById("closeDrawerBtn");

        const openDrawer = () => {
            if (drawer && backdrop) {
                drawer.classList.add("open");
                backdrop.classList.add("open");
            }
        };
        const closeDrawer = () => {
            if (drawer && backdrop) {
                drawer.classList.remove("open");
                backdrop.classList.remove("open");
            }
        };

        openBtns.forEach(b => { if (b) b.addEventListener("click", openDrawer); });
        if (closeBtn) closeBtn.addEventListener("click", closeDrawer);
        if (backdrop) backdrop.addEventListener("click", closeDrawer);
    }

    function renderCategoriesGrid() {
        const grid = document.getElementById("ebdpCategoriesGrid");
        if (!grid) return;

        grid.innerHTML = CATEGORIES.map(c => `
            <a href="${pagesPrefix}technicians.html?categoryId=${c.id}" class="card card-hover reveal">
                <div class="category-img">
                    <img src="${rootPrefix}${c.img}" alt="${c.name}">
                </div>
                <div class="card-body">
                    <h3 style="margin:0 0 0.4rem;font-size:1.05rem;color:var(--navy);" data-i18n="${c.key}">${c.name}</h3>
                    <p style="margin:0;font-size:0.88rem;color:var(--muted);">${c.desc}</p>
                </div>
            </a>
        `).join("");
    }

    document.addEventListener("DOMContentLoaded", () => {
        renderSharedLayout();
        renderCategoriesGrid();
        bindNavigationEvents();
        if (window.EbdpI18n) {
            window.EbdpI18n.applyTranslations(window.EbdpI18n.getCurrentLanguage());
        }
        if (window.EbdpAnimations) {
            window.EbdpAnimations.initScrollReveal();
        }
    });
})();
