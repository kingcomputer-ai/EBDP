import { useEffect, useMemo, useRef, useState } from "react";
import "./original-ui/tokens.css";
import "./original-ui/style.css";
import "./original-ui/category-sidebar.css";
import "./original-ui/responsive.css";

const BACKEND = (import.meta.env.VITE_BACKEND_URL || "http://localhost:8080").replace(/\/$/, "");
const IMAGE = (path) => path ? (path.startsWith("http") ? path : `${BACKEND}${path.startsWith("/") ? "" : "/"}${path}`) : "";

const groups = [
  { id: "groupElectronics", title: "Electronics & Technology", icon: "bi-cpu", match: (n) => /computer|mobile|television/i.test(n) },
  { id: "groupAppliances", title: "Home Appliances", icon: "bi-house-gear", match: (n) => /refrigerator|washing|appliance/i.test(n) },
  { id: "groupHomeBuilding", title: "Home & Building", icon: "bi-building-gear", match: (n) => /electrical|plumbing|furniture/i.test(n) },
  { id: "groupVehicle", title: "Vehicle Services", icon: "bi-car-front", match: (n) => /vehicle|motorcycle/i.test(n) },
  { id: "groupOther", title: "Other Services", icon: "bi-tools", match: (n) => !/computer|mobile|television|refrigerator|washing|appliance|electrical|plumbing|furniture|vehicle|motorcycle/i.test(n) },
];

function App() {
  const [data, setData] = useState(null);
  const [keyword, setKeyword] = useState("");
  const [categoryFilter, setCategoryFilter] = useState("");
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [collapsed, setCollapsed] = useState({});
  const [error, setError] = useState("");
  const drawer = useRef(null);
  const closeButton = useRef(null);
  const lastTrigger = useRef(null);

  useEffect(() => {
    let active = true;
    fetch(`${BACKEND}/api/public/home`)
      .then((response) => { if (!response.ok) throw new Error("Homepage data is temporarily unavailable."); return response.json(); })
      .then((payload) => { if (active) setData(payload); })
      .catch(() => { if (active) setError("Live platform information could not be loaded. Please try again shortly."); });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (drawerOpen) closeButton.current?.focus();
  }, [drawerOpen]);

  useEffect(() => {
    const onKey = (event) => {
      if (event.key === "Escape" && drawerOpen) closeDrawer();
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [drawerOpen]);

  const categories = data?.categories || [];
  const visibleCategories = useMemo(() => categories.filter((c) => `${c.name} ${c.description || ""}`.toLowerCase().includes(categoryFilter.toLowerCase())), [categories, categoryFilter]);
  const technicians = data?.technicians || [];
  const stats = data?.stats || {};

  function openDrawer(event) {
    lastTrigger.current = event?.currentTarget || document.activeElement;
    setDrawerOpen(true);
  }
  function closeDrawer() {
    setDrawerOpen(false);
    requestAnimationFrame(() => lastTrigger.current?.focus?.());
  }
  function categoryLink(id) { return `${BACKEND}/technicians?categoryId=${encodeURIComponent(id)}`; }
  function search(event) {
    event.preventDefault();
    const value = keyword.trim();
    window.location.href = `${BACKEND}/technicians${value ? `?keyword=${encodeURIComponent(value)}` : ""}`;
  }

  return (
    <div data-ramp="ink">
      <header className="navbar navbar-expand-lg navbar-light ebdp-navbar sticky-top">
        <div className="container">
          <div className="d-flex align-items-center gap-2 me-lg-3">
            <button type="button" onClick={openDrawer} className="ebdp-icon-btn" aria-label="Open repair categories"><i className="bi bi-list" /></button>
            <a className="navbar-brand m-0" href={BACKEND + "/"}><span className="ebdp-brand-mark"><i className="bi bi-tools" /></span><span>EBDP <span className="ebdp-brand-sub">Smart Repair</span></span></a>
          </div>
          <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#ebdpNav" aria-controls="ebdpNav" aria-expanded="false" aria-label="Toggle navigation"><span className="navbar-toggler-icon" /></button>
          <div className="collapse navbar-collapse" id="ebdpNav">
            <ul className="navbar-nav mx-lg-auto mb-2 mb-lg-0 align-items-lg-center gap-lg-1">
              <li className="nav-item"><a className="nav-link" href={BACKEND + "/"}>Home</a></li>
              <li className="nav-item"><button type="button" onClick={openDrawer} className="ebdp-nav-trigger my-1 my-lg-0"><i className="bi bi-grid" /> All Categories</button></li>
              <li className="nav-item"><a className="nav-link" href={BACKEND + "/technicians"}>Find Technicians</a></li>
              <li className="nav-item"><a className="nav-link" href={BACKEND + "/about"}>About Us</a></li>
              <li className="nav-item"><a className="nav-link" href={BACKEND + "/contact"}>Contact</a></li>
            </ul>
            <div className="d-flex align-items-center flex-wrap flex-lg-nowrap gap-2 mt-2 mt-lg-0">
              <div className="ebdp-lang-group" role="group" aria-label="Language selection"><a className="ebdp-lang-link is-active" href={BACKEND + "/?lang=en"}>EN</a><a className="ebdp-lang-link" href={BACKEND + "/?lang=am"}>አማ</a></div>
              <div className="d-flex align-items-center gap-2"><a href={BACKEND + "/login"} className="ebdp-login-link">Login</a><a href={BACKEND + "/register"} className="btn btn-ebdp btn-sm">Register</a></div>
            </div>
          </div>
        </div>
      </header>

      <div className={`category-sidebar-backdrop ${drawerOpen ? "show" : ""}`} onClick={closeDrawer} aria-hidden={!drawerOpen} />
      <aside ref={drawer} id="categorySidebarDrawer" className={`category-sidebar-drawer ${drawerOpen ? "open" : ""}`} aria-hidden={!drawerOpen} aria-label="Repair categories">
        <div className="category-sidebar-header"><div className="d-flex align-items-center gap-2 fw-semibold"><i className="bi bi-grid" /> All Repair Categories</div><button ref={closeButton} type="button" onClick={closeDrawer} className="category-sidebar-close" aria-label="Close categories"><i className="bi bi-x-lg" /></button></div>
        <div className="category-sidebar-body">
          {groups.map((group) => <div key={group.id}>
            <button type="button" className={`category-group-header ${collapsed[group.id] ? "collapsed" : ""}`} data-group-target={group.id} onClick={() => setCollapsed((old) => ({ ...old, [group.id]: !old[group.id] }))}>
              <span><i className={`bi ${group.icon} me-2`} />{group.title}</span><i className="bi bi-chevron-down category-group-chevron" />
            </button>
            {!collapsed[group.id] && <ul id={group.id} className="category-group-list">
              {categories.filter((c) => group.match(c.name)).map((c) => <li key={c.id}><a href={categoryLink(c.id)} className="category-sidebar-link"><span><i className={`bi me-2 ${c.iconClass || "bi-wrench"}`} />{c.name}</span><span className="category-count">{data?.sidebarCategoryCounts?.[c.id] ?? 0}</span></a></li>)}
            </ul>}
          </div>)}
        </div>
      </aside>

      <main>
        <section className="ebdp-home-hero">
          <img src={IMAGE("/images/ebdp-hero.webp")} alt="EBDP Smart Repair technician servicing electronic hardware in Debre Berhan" className="ebdp-hero-bg" fetchPriority="high" />
          <div className="ebdp-hero-scrim" aria-hidden="true" />
          <div className="container ebdp-hero-inner"><div className="ebdp-hero-content">
            <h1 className="ebdp-hero-title">Find Trusted Repair Technicians in Debre Berhan</h1>
            <p className="ebdp-hero-subtitle">Connect with verified local technicians for home and workshop repairs.</p>
            <form onSubmit={search} className="ebdp-hero-search" role="search"><label htmlFor="heroKeywordInput" className="visually-hidden">Search technicians or kebele...</label><input id="heroKeywordInput" type="search" value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Search technicians or kebele..." /><button type="submit" className="btn btn-ebdp-navy"><i className="bi bi-search" /><span>Search</span></button></form>
            <div className="ebdp-hero-actions"><a href="#categories" className="btn btn-ebdp">Browse Services</a><a href={BACKEND + "/technicians"} className="ebdp-hero-link"><span>Find a Technician</span><i className="bi bi-arrow-right ebdp-hero-link-icon" /></a></div>
            <div className="ebdp-hero-concepts">
              <a href="#why-choose" className="ebdp-hero-concept-card"><img src={IMAGE("/images/hero-concept-home.webp")} alt="Technician performing on-site home appliance diagnostics" className="ebdp-hero-concept-img" /><div className="min-w-0"><div className="ebdp-hero-concept-title">Home Service</div><div className="ebdp-hero-concept-sub">On-site diagnostics</div></div></a>
              <a href={BACKEND + "/technicians"} className="ebdp-hero-concept-card"><img src={IMAGE("/images/hero-concept-workshop.webp")} alt="Precision smartphone and laptop component repair in a local workshop" className="ebdp-hero-concept-img" /><div className="min-w-0"><div className="ebdp-hero-concept-title">Workshop Service</div><div className="ebdp-hero-concept-sub">Precision bench care</div></div></a>
            </div>
          </div></div>
        </section>

        <section id="categories" className="ebdp-section"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">Repair Service Categories</h2><p className="ebdp-section-desc">Browse the repair categories to match your exact device or home issue.</p></div><div className="d-flex flex-wrap gap-2 align-items-center"><label htmlFor="homeCategoryFilter" className="visually-hidden">Filter categories</label><input id="homeCategoryFilter" type="search" className="ebdp-filter-input" placeholder="Filter categories..." value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)} /><a href={BACKEND + "/technicians"} className="btn-ebdp-outline">All Technicians</a></div></div>
          {error && <div className="ebdp-empty-panel" role="status">{error}</div>}
          {!error && data && categories.length === 0 && <div className="ebdp-empty-panel">No active repair categories are currently listed.</div>}
          <div className="ebdp-category-directory">{visibleCategories.map((cat) => <a key={cat.id} href={categoryLink(cat.id)} data-category-text={`${cat.name} ${cat.description || ""}`} className="ebdp-category-tile home-category-item"><img src={IMAGE(cat.imageUrl)} alt={cat.name} className="ebdp-category-bg" loading="lazy" /><span className="ebdp-category-scrim" aria-hidden="true" /><div className="ebdp-category-content"><h3 className="ebdp-category-name"><i className={`bi ebdp-category-icon ${cat.iconClass || "bi-wrench"}`} /><span>{cat.name}</span></h3><p className="ebdp-category-desc">{cat.description}</p><div className="ebdp-category-foot"><span className="ebdp-category-count"><i className="bi bi-people" />{data?.sidebarCategoryCounts?.[cat.id] ?? 0} techs</span><span className="ebdp-category-arrow"><i className="bi bi-arrow-right" /></span></div></div></a>)}</div>
          {data && categories.length > 0 && <div className="ebdp-category-footer-action"><button type="button" onClick={openDrawer} className="btn btn-ebdp-navy">All Repair Categories <i className="bi bi-chevron-right" /></button></div>}
        </div></section>

        <section id="how-it-works" className="ebdp-section ebdp-section-surface"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">How It Works</h2><p className="ebdp-section-desc">Home Service &amp; Workshop Service</p></div><a href={BACKEND + "/register"} className="ebdp-text-link">Register <i className="bi bi-arrow-right" /></a></div>
          <ol className="ebdp-process-list">
            {[
              ["bi-search","1. Find a Repair Service","Browse repair categories to match your exact device or home issue.","/images/cat-computer.jpg"],
              ["bi-shield-check","2. Choose a Verified Technician","Compare verified Debre Berhan technicians, ratings, and workshops.","/images/ebdp-hero.webp"],
              ["bi-calendar2-check","3. Submit Your Repair Request","Pick Home Service or Workshop Service and choose your preferred date.","/images/cat-phone.jpg"],
              ["bi-graph-up-arrow","4. Confirm the Estimate and Track Progress","Review the ETB cost estimate, confirm, track progress, and leave a review.","/images/service-modes.jpg"]
            ].map((step, i) => <li className="ebdp-process-row" key={step[0]}><div className="ebdp-process-track"><span className="ebdp-process-num">{String(i + 1).padStart(2,"0")}</span></div><div className="ebdp-process-card"><div className="ebdp-process-icon"><i className={`bi ${step[0]}`} /></div><div className="ebdp-process-copy"><h3 className="ebdp-step-title">{step[1]}</h3><p className="ebdp-step-desc">{step[2]}</p></div><div className="ebdp-process-media"><img src={IMAGE(step[3])} alt="" className="ebdp-process-img" loading="lazy" /></div></div></li>)}
          </ol>
        </div></section>

        <section id="why-choose" className="ebdp-section"><div className="container"><div className="ebdp-split-layout">
          <div className="ebdp-modes-frame"><img src={IMAGE("/images/service-modes.jpg")} alt="Repair tools prepared for Debre Berhan home visits and workshop drop-offs" className="ebdp-modes-img" loading="lazy" /><div className="ebdp-modes-caption">Home Service • Workshop Service</div></div>
          <div><h2 className="ebdp-section-title">Why Choose EBDP?</h2><p className="ebdp-section-desc">Debre Berhan Smart Repair — transparent workflow built for local accountability.</p><ul className="ebdp-guarantee-list">
            <li className="ebdp-guarantee-item"><i className="bi bi-patch-check" /><div><h3 className="ebdp-step-title">Verified Technicians</h3><p className="ebdp-step-desc">Every technician is reviewed and approved by an administrator before appearing publicly.</p></div></li>
            <li className="ebdp-guarantee-item"><i className="bi bi-cash-coin" /><div><h3 className="ebdp-step-title">Transparent Cost Estimates</h3><p className="ebdp-step-desc">Technicians send clear ETB labor &amp; parts estimates that you must confirm before work starts.</p></div></li>
            <li className="ebdp-guarantee-item"><i className="bi bi-activity" /><div><h3 className="ebdp-step-title">Repair Progress Tracking</h3><p className="ebdp-step-desc">Follow every step from PENDING to COMPLETED with full status audit history.</p></div></li>
          </ul></div>
        </div></div></section>

        <section id="platform-activity" className="ebdp-section ebdp-section-surface"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">Platform Activity and Customer Reviews</h2><p className="ebdp-section-desc">Debre Berhan, Ethiopia — figures calculated directly from live platform records.</p></div><a href={BACKEND + "/technicians"} className="ebdp-text-link">View All <i className="bi bi-arrow-right" /></a></div>
          <div className="ebdp-stats-strip">
            {[[stats.customers,"Registered Customers"],[stats.verifiedTechnicians,"Verified Technicians"],[stats.completedRepairs,"Completed Repairs"],[stats.categories,"Repair Service Categories"]].map(([value,label]) => <div className="ebdp-stat-cell" key={label}><p className="ebdp-stat-value">{value ?? "—"}</p><div className="ebdp-stat-label">{label}</div></div>)}
          </div>
          <div className="ebdp-proof-split"><div><div className="ebdp-sub-header"><h3 className="ebdp-sub-title">Featured Verified Technicians</h3><a href={BACKEND + "/technicians"} className="ebdp-text-link">View All</a></div>
            {data && technicians.length === 0 && <div className="ebdp-empty-panel">No verified technicians are currently listed.</div>}
            <div className="ebdp-tech-list">{technicians.map((tech) => <article className="ebdp-tech-card" key={tech.id}><div className="ebdp-tech-head"><div className="ebdp-tech-identity"><span className="ebdp-tech-monogram">{(tech.fullName || "T").slice(0,1).toUpperCase()}</span><div className="min-w-0"><h4 className="ebdp-tech-name">{tech.fullName}</h4><div className="ebdp-meta-line">{tech.workshopName}{tech.serviceArea ? " • " + tech.serviceArea : ""}</div></div></div><span className="ebdp-status-text"><span className="ebdp-status-dot" />Verified</span></div><p className="ebdp-tech-bio">{tech.experienceYears ?? 0} years of repair experience</p><div className="ebdp-tech-foot"><span className="ebdp-meta-line">{tech.experienceYears ?? 0} yrs • {tech.completedJobs ?? 0} jobs • {Number(tech.rating || 0) > 0 ? Number(tech.rating).toFixed(1) + "/5.0" : "New"}</span><div className="d-flex gap-2"><a href={BACKEND + "/technicians/" + tech.id} className="btn-ebdp-outline btn-sm">Profile</a><a href={BACKEND + "/customer/requests/new?technicianId=" + tech.id} className="btn btn-ebdp btn-sm">Book Service</a></div></div></article>)}</div>
          </div><aside className="ebdp-reviews-panel"><div className="ebdp-sub-header"><h3 className="ebdp-sub-title">Recent Customer Reviews</h3></div>{(data?.recentReviews || []).length === 0 ? <div className="ebdp-empty-panel">No customer reviews have been published yet.</div> : <div className="ebdp-review-list">{data.recentReviews.map((review) => <article className="ebdp-review-item" key={review.id}><div className="ebdp-review-top"><div className="ebdp-stars" aria-label={`${review.rating} out of 5 stars`}>{[1,2,3,4,5].map((star) => <i key={star} className={`bi ${star <= review.rating ? "bi-star-fill is-filled" : "bi-star"}`} aria-hidden="true" />)}</div><span className="ebdp-mono ebdp-review-score">{review.rating}/5</span></div>{review.comment && <blockquote className="ebdp-review-quote">{review.comment}</blockquote>}<div className="ebdp-review-author"><strong className="ebdp-review-customer">{review.customerName}</strong><span className="ebdp-meta-line">Technician: {review.technicianName}</span></div></article>)}</div>}</aside></div>
        </div></section>
      </main>

      <footer className="ebdp-footer"><div className="container"><div className="row g-4 pb-4 ebdp-footer-divider">
        <div className="col-md-4"><h5 className="ebdp-footer-title"><i className="bi bi-tools me-2" />EBDP Smart Repair</h5><p className="small mb-0">Ethiopian Business Digital Platform — connecting Debre Berhan residents with verified local repair technicians for transparent, reliable home and workshop services.</p></div>
        <div className="col-6 col-md-2"><h6 className="ebdp-footer-title">Quick Links</h6><ul className="list-unstyled mb-0"><li><a href={BACKEND + "/"} className="ebdp-footer-link">Home</a></li><li><a href={BACKEND + "/technicians"} className="ebdp-footer-link">Find Technicians</a></li><li><a href={BACKEND + "/about"} className="ebdp-footer-link">About Us</a></li><li><a href={BACKEND + "/contact"} className="ebdp-footer-link">Contact</a></li></ul></div>
        <div className="col-6 col-md-3"><h6 className="ebdp-footer-title">Popular Services</h6><ul className="list-unstyled mb-0"><li><a href={BACKEND + "/technicians"} className="ebdp-footer-link">Computer &amp; Laptop Repair</a></li><li><a href={BACKEND + "/technicians"} className="ebdp-footer-link">Mobile Phone Repair</a></li><li><a href={BACKEND + "/technicians"} className="ebdp-footer-link">Electrical &amp; Plumbing</a></li><li><a href={BACKEND + "/technicians"} className="ebdp-footer-link">Appliance &amp; Vehicle Repair</a></li></ul></div>
        <div className="col-md-3"><h6 className="ebdp-footer-title">Contact Info</h6><p className="small mb-1"><i className="bi bi-geo-alt me-2" />Debre Berhan, Amhara Region, Ethiopia</p><p className="small mb-1"><i className="bi bi-envelope me-2" />support@ebdp.et</p><p className="small mb-0"><i className="bi bi-telephone me-2" />+251 11 681 0001</p></div>
      </div><div className="d-flex flex-column flex-md-row justify-content-between align-items-center pt-3 small gap-2"><div>© 2026 EBDP — Debre Berhan Smart Repair Service Management System. All rights reserved.</div><div>Department of Computer Science | 3rd Year Project</div></div></div></footer>
    </div>
  );
}
export default App;
