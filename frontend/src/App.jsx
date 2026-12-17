import { useEffect, useState } from "react";

const BACKEND = (import.meta.env.VITE_BACKEND_URL || "https://ebdp-backend-production.onrender.com").replace(/\/$/, "");

const fallbackCategories = [
  { id: null, name: "Computer and Laptop Repair", description: "Hardware, software and device repairs", icon: "💻" },
  { id: null, name: "Mobile Phone Repair", description: "Phone diagnostics and repair", icon: "📱" },
  { id: null, name: "Electrical Repair", description: "Home electrical services", icon: "⚡" },
  { id: null, name: "Plumbing Repair", description: "Pipes, taps and water systems", icon: "🚿" },
  { id: null, name: "Refrigerator and Washing Machine Repair", description: "Household appliance repair", icon: "🧊" },
  { id: null, name: "Vehicle and Motorcycle Repair", description: "Local vehicle service specialists", icon: "🚗" },
];

function iconForCategory(name = "") {
  const n = name.toLowerCase();
  if (n.includes("computer") || n.includes("laptop")) return "💻";
  if (n.includes("phone") || n.includes("mobile")) return "📱";
  if (n.includes("television") || n.includes("tv")) return "📺";
  if (n.includes("refrigerator") || n.includes("washing") || n.includes("appliance")) return "🧊";
  if (n.includes("electrical")) return "⚡";
  if (n.includes("plumbing")) return "🚿";
  if (n.includes("vehicle") || n.includes("motorcycle")) return "🚗";
  if (n.includes("furniture")) return "🪑";
  return "🔧";
}

function App() {
  const [keyword, setKeyword] = useState("");
  const [mobileOpen, setMobileOpen] = useState(false);
  const [categories, setCategories] = useState(fallbackCategories);
  const [technicians, setTechnicians] = useState([]);
  const [techsLoaded, setTechsLoaded] = useState(false);

  const searchUrl = `${BACKEND}/technicians${keyword.trim() ? `?keyword=${encodeURIComponent(keyword.trim())}` : ""}`;

  useEffect(() => {
    let active = true;

    // Prefer the combined homepage endpoint to avoid multiple round trips.
    fetch(`${BACKEND}/api/public/home`)
      .then((res) => {
        if (!res.ok) throw new Error("Homepage API unavailable");
        return res.json();
      })
      .then((data) => {
        if (!active) return;
        if (Array.isArray(data.categories) && data.categories.length > 0) {
          setCategories(data.categories.map((category) => ({
            id: category.id,
            name: category.name,
            description: category.description || "",
            icon: iconForCategory(category.name),
          })));
        }
        if (Array.isArray(data.technicians)) {
          setTechnicians(data.technicians.slice(0, 6));
        }
        setTechsLoaded(true);
      })
      .catch(() => {
        // Keep older backend versions compatible while the new endpoint rolls out.
        Promise.all([
          fetch(`${BACKEND}/api/public/categories`).then((res) => res.ok ? res.json() : []),
          fetch(`${BACKEND}/api/public/technicians?sort=rating`).then((res) => res.ok ? res.json() : []),
        ])
          .then(([categoryData, technicianData]) => {
            if (!active) return;
            if (Array.isArray(categoryData) && categoryData.length > 0) {
              setCategories(categoryData.map((category) => ({
                id: category.id,
                name: category.name,
                description: category.description || "",
                icon: iconForCategory(category.name),
              })));
            }
            if (Array.isArray(technicianData)) setTechnicians(technicianData.slice(0, 6));
          })
          .catch(() => {})
          .finally(() => {
            if (active) setTechsLoaded(true);
          });
      });

    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="site-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="EBDP home"><span className="brand-mark">E</span><span>EBDP <small>SMART REPAIR</small></span></a>
        <button className="menu-toggle" onClick={() => setMobileOpen(!mobileOpen)} aria-label="Toggle navigation">☰</button>
        <nav className={mobileOpen ? "nav-links open" : "nav-links"}>
          <a href="#services" onClick={() => setMobileOpen(false)}>Services</a>
          <a href={`${BACKEND}/technicians`}>Find technicians</a>
          <a href={`${BACKEND}/about`}>About</a>
          <a href={`${BACKEND}/contact`}>Contact</a>
        </nav>
        <div className="nav-actions">
          <a className="login-link" href={`${BACKEND}/login`}>Log in</a>
          <a className="button button-small" href={`${BACKEND}/register`}>Create account</a>
        </div>
      </header>

      <main>
        <section className="hero">
          <div className="hero-copy">
            <div className="eyebrow"><span className="live-dot"></span> LOCAL REPAIR SERVICES · DEBRE BERHAN</div>
            <h1>Repair made easier.<br /><span>Trust built locally.</span></h1>
            <p className="hero-description">Find verified repair technicians for your home, devices and business. Discover local skills and get the help you need.</p>
            <form className="search-box" onSubmit={(event) => { event.preventDefault(); window.location.href = searchUrl; }}>
              <span className="search-icon">⌕</span>
              <input value={keyword} onChange={(event) => setKeyword(event.target.value)} placeholder="What needs repairing?" aria-label="Search repair technicians" />
              <button className="button" type="submit">Find a technician <span>→</span></button>
            </form>
            <div className="hero-note"><span>✓</span> Browse local technicians and their services</div>
          </div>
          <div className="hero-art" role="img" aria-label="Repair technician working in a workshop">
            <div className="art-orbit orbit-one"></div><div className="art-orbit orbit-two"></div>
            <div className="tool-card"><span>🔧</span><div><strong>Local expertise</strong><small>Services near you</small></div></div>
            <div className="art-center"><div className="gear">⚙</div><span>SMART<br/>REPAIR</span></div>
            <div className="trust-card"><span className="check-bubble">✓</span><div><strong>Verified professionals</strong><small>Find the right help</small></div></div>
          </div>
        </section>

        <section className="trust-strip">
          <div><strong>Local first</strong><span>Focused on Debre Berhan</span></div>
          <div><strong>Multiple services</strong><span>One place to find repair help</span></div>
          <div><strong>Clear profiles</strong><span>Explore technician details</span></div>
        </section>

        <section className="services-section" id="services">
          <div className="section-heading">
            <div><div className="eyebrow dark">WHAT DO YOU NEED FIXED?</div><h2>Explore repair services</h2><p>Choose a service to browse technicians working in that area.</p></div>
            <a className="text-link" href={`${BACKEND}/technicians`}>Browse all technicians <span>→</span></a>
          </div>
          <div className="category-grid">
            {categories.map((item) => {
              const targetHref = item.id
                ? `${BACKEND}/technicians?categoryId=${encodeURIComponent(item.id)}`
                : `${BACKEND}/technicians?keyword=${encodeURIComponent(item.name)}`;
              return (
                <a className="category-card" href={targetHref} key={item.name}>
                  <span className="category-icon">{item.icon}</span>
                  <strong>{item.name}</strong><span className="category-detail">{item.description}</span><span className="card-arrow">↗</span>
                </a>
              );
            })}
          </div>
        </section>

        {techsLoaded && technicians.length > 0 && (
          <section className="services-section" id="verified-technicians">
            <div className="section-heading">
              <div><div className="eyebrow dark">VERIFIED PROFESSIONALS</div><h2>Featured technicians in Debre Berhan</h2><p>Administrator-verified technicians ready for home or workshop service.</p></div>
              <a className="text-link" href={`${BACKEND}/technicians`}>View directory <span>→</span></a>
            </div>
            <div className="category-grid">
              {technicians.map((tech) => (
                <a className="category-card" href={`${BACKEND}/technicians/${tech.id}`} key={tech.id}>
                  <span className="category-icon">✓</span>
                  <strong>{tech.fullName}</strong>
                  <span className="category-detail">{tech.workshopName || tech.serviceArea || "Debre Berhan"}</span>
                  <span className="category-detail">{tech.rating > 0 ? `★ ${tech.rating} / 5.0` : "New"} · {tech.completedJobs} completed</span>
                  <span className="card-arrow">↗</span>
                </a>
              ))}
            </div>
          </section>
        )}

        <section className="cta-panel">
          <div><div className="eyebrow">GET STARTED</div><h2>Ready to find the right repair professional?</h2><p>Visit the EBDP marketplace to search verified technician profiles and explore available services.</p></div>
          <a className="button button-light" href={`${BACKEND}/technicians`}>Explore technicians <span>→</span></a>
        </section>
      </main>

      <footer className="footer">
        <a className="brand footer-brand" href="#"><span className="brand-mark">E</span><span>EBDP <small>SMART REPAIR</small></span></a>
        <p>Connecting Debre Berhan with local repair expertise.</p>
        <div className="footer-links"><a href={`${BACKEND}/about`}>About</a><a href={`${BACKEND}/contact`}>Contact</a><a href={`${BACKEND}/login`}>Log in</a></div>
        <small className="copyright">© 2026 EBDP Smart Repair · Debre Berhan, Ethiopia</small>
      </footer>
    </div>
  );
}

export default App;
