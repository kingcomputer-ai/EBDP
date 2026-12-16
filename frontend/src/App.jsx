import { useState } from "react";

const BACKEND = (import.meta.env.VITE_BACKEND_URL || "https://ebdp-backend.onrender.com").replace(/\/$/, "");

const categories = [
  { icon: "💻", title: "Computer & Laptop", detail: "Hardware, software and device repairs" },
  { icon: "📱", title: "Mobile Phones", detail: "Phone diagnostics and repair" },
  { icon: "⚡", title: "Electrical", detail: "Home electrical services" },
  { icon: "🚿", title: "Plumbing", detail: "Pipes, taps and water systems" },
  { icon: "🧊", title: "Appliances", detail: "Household appliance repair" },
  { icon: "🚗", title: "Vehicle Repair", detail: "Local vehicle service specialists" },
];

function App() {
  const [keyword, setKeyword] = useState("");
  const [mobileOpen, setMobileOpen] = useState(false);
  const searchUrl = `${BACKEND}/technicians${keyword.trim() ? `?keyword=${encodeURIComponent(keyword.trim())}` : ""}`;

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
            {categories.map((item) => (
              <a className="category-card" href={`${BACKEND}/technicians?keyword=${encodeURIComponent(item.title)}`} key={item.title}>
                <span className="category-icon">{item.icon}</span>
                <strong>{item.title}</strong><span className="category-detail">{item.detail}</span><span className="card-arrow">↗</span>
              </a>
            ))}
          </div>
        </section>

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
