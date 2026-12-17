# EBDP Smart Repair — Design System & UI Direction

## Direction

```
Product:   EBDP connects Debre Berhan residents with verified local repair technicians for transparent home and workshop services.
Character: calm, exact, trustworthy
World:     technical service ledger and workshop daylight
Moments:   full-bleed EBDP workshop hero (ebdp-hero.webp) with readable left navy scrim + live 9-category repair directory and database metrics
Signature: tabular-nums service figures, 6px solid status dots without pill boxes, and 1px hairline rule rows
```

- **Tokens:** `src/main/resources/static/css/tokens.css`
- **Brand:** `--brand: #1769e8` (primary CTAs, active navigation links, focus rings), `--brand-navy: #102b50` (brand mark, hero scrim, grounded footer), `--accent-cyan: #12bceb` (restrained accent highlights exclusively on `--brand-navy` surfaces)
- **Surfaces:** `--bg: #f2f6fc` page canvas, `--surface: #ffffff` navigation and primary cards, `--surface-1: #eaf0f8` subtle nested steps
- **Ink:** `--text-1: #121e33` (ink-adjusted from `#152238` for >=13:1 on stepped surfaces), `--text-2: #52647c`, `--text-3: #495a72`; semantic states `--success: #116947`, `--warning: #9a4a00`, `--danger: #b91c1c` (WCAG >= 4.5:1 verified across stepped surfaces)
- **Typography:** `Plus Jakarta Sans` (weights 400–600) + `JetBrains Mono` for `tabular-nums` request IDs, ratings, ETB figures, and category counts

## Removed patterns

Every pattern removed during the EBDP homepage and shared chrome redesign stays permanently banned across future UI work:

- **Orange gradient navigation bar:** Removed `linear-gradient(90deg, #f97316 0%, #ea580c 100%)` from `.ebdp-navbar` and `.category-sidebar-header`; replaced with solid `--surface` (`#ffffff`) and `1px solid var(--border-subtle)` bottom border.
- **Dark navy gradient hero banner:** Removed `linear-gradient(135deg, #13293d, #1e3d59)` dark hero box; replaced with a light asymmetric split hero on `--surface` / `--bg`.
- **Pills, badges, chips, and eyebrows:** Removed `.badge`, `.rounded-pill`, `.category-icon-badge`, and boxed status/category tags on the homepage; live verification and counts use plain `--text-1` / `--text-2` with an optional 6px solid dot (`--success` / `--brand` / `--warning`).
- **Colored side-stripe callouts:** Removed `.border-start.border-4.border-info` and `.border-warning` from Home Service / Workshop Service blocks; replaced with hairline-separated rows.
- **Repeated 3-column and 4-column identical card grids:** Removed the 4 identical "How It Works" step cards, 3 identical "Why Choose EBDP?" benefit cards, and uniform 3-column category card stack; replaced with varied compositions (featured + hairline directory list for the 9 categories, numbered hairline sequence paired with benefits split, and an open tabular-nums metrics bar above real reviews).
- **Heavy 700+ font weights on headings:** Replaced `fw-bold` headings with weights 500–600 and size-driven hierarchy.
- **Dead `#` social links in footer:** Removed placeholder `href="#"` social icon links from `fragments/layout.html` footer.
- **Raw scattered hex colors and `100vh`:** Replaced raw hex colors in `style.css`, `category-sidebar.css`, and `responsive.css` with token references and `100dvh`.
