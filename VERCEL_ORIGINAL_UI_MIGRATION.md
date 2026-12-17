# Original Thymeleaf UI migration map (Vercel)

## Goal

Move the existing public UI to Vercel without redesigning it. The original Spring MVC/Thymeleaf application remains the production UI until the replacement has passed visual, functional, and security checks. Do not point users at the React prototype as a replacement for the original design.

## Verified homepage source

- Page: `src/main/resources/templates/public/home.html`
- Shared page shell: `src/main/resources/templates/fragments/layout.html`
- Global category drawer: `src/main/resources/templates/fragments/category-sidebar.html`
- Category drawer behavior: `src/main/resources/static/js/category-sidebar.js`
- Shared behavior: `src/main/resources/static/js/ebdp.js`
- Design tokens: `src/main/resources/static/css/tokens.css`
- Homepage styles: `src/main/resources/static/css/style.css`
- Drawer styles: `src/main/resources/static/css/category-sidebar.css`
- Responsive rules: `src/main/resources/static/css/responsive.css`
- Bootstrap 5.3.3 and Bootstrap Icons 1.11.3 are loaded by the shared layout.
- Homepage imagery is under `src/main/resources/static/images/`, including `ebdp-hero.webp`, `hero-concept-home.webp`, `hero-concept-workshop.webp`, `service-modes.jpg`, and category images.

## Homepage data contract already available

`GET /api/public/home` currently returns:
- `stats`: customers, verifiedTechnicians, completedRepairs, categories
- `categories`: id, name, description, iconClass, imageUrl
- `technicians`: id, fullName, workshopName, serviceArea, experienceYears, rating, completedJobs
- `sidebarCategoryCounts`: public verified/active technician counts by category
- `recentReviews`: latest visible reviews only, with rating/comment and public names
- `featuredListings`: currently active paid campaigns for eligible verified technicians
- `homeAds`: active, approved homepage ads. The API returns only a backend click-tracking path, never the advertiser's raw destination URL.
- `stats`: customers, verifiedTechnicians, completedRepairs, categories

The React homepage now consumes these public fields. It also has an EN/Amharic client-side language toggle. Amharic coverage now includes the hero, navigation, category directory, how-it-works steps, service modes, benefits, platform proof headings, selected status labels, homepage footer/navigation labels, contact location, and selected error/empty states. Dynamic category names and descriptions remain supplied by backend data; the original Thymeleaf message bundles remain the translation reference.

## Migration sequence

1. Preserve the existing template, CSS, JS, and image files as the visual source of truth. Do not restyle or replace them with the current React prototype.
2. Copy the required static assets into the Vercel frontend's public asset tree with their paths and filenames intact. Use the existing Bootstrap and icon versions initially.
3. Convert the homepage template into a Vercel-renderable page by removing only Thymeleaf attributes and replacing server expressions with escaped API data. Keep the original class names and DOM hierarchy.
4. Implement the category drawer, category filtering, locale switching, and responsive navigation using the existing behavior and markup.
5. Extend the public API only for data the page actually needs. Keep ad click tracking and destination validation on the backend; do not expose ad destinations as arbitrary client redirects.
6. Verify mobile/desktop screenshots against the current Render homepage, test empty/loading/error states, and verify every link and search query.
7. Migrate technician directory/profile and public contact/auth pages before changing the Vercel domain routing. The About, Contact information, Technician Directory, and public Technician Profile pages are now available in the React frontend. Contact message submission, login/register, logout, notifications, and authenticated role-specific navigation remain on Spring until a session/CSRF-aware plan is implemented. An authenticated minimal session endpoint has been added and tested, but is not yet wired to React because cross-origin session and CSRF behavior still needs an explicit deployment design.

## Security and cutover constraints

- Spring Security currently owns form login, server sessions, role checks, logout, and CSRF-protected forms. A static Vercel page cannot replace these by simply calling the current public JSON endpoints.
- Do not disable CSRF, loosen role checks, or set permissive credentialed CORS to make the frontend appear functional.
- Keep protected workflows and the existing Thymeleaf routes on Render until a tested authentication/session architecture is in place.
- The React/Vite app currently has a different visual design and links many actions back to backend-rendered pages; it is a prototype, not the original UI migration.
- No Render or Vercel deployment is implied by this document.

## Acceptance checklist

- [ ] Original layout, typography, colors, spacing, images, and responsive breakpoints match the Render homepage.
- [ ] Category drawer opens/closes by button, backdrop, and Escape; focus returns to the trigger.
- [ ] Category filtering and category links work with live API data.
- [ ] Homepage stats and featured technician cards use live values.
- [x] Reviews, category counts, sponsored listings, and ads are exposed through the public API and rendered in the React homepage.
- [ ] EN/Amharic switching covers every visible homepage string, shared navigation/footer, and all dynamic empty/error states.
- [ ] No broken image, CSS, JS, or font requests on the Vercel domain.
- [ ] Search, login, registration, logout, and protected links retain backend security guarantees.
- [ ] Mobile and desktop visual regression checks pass before cutover.


## Current implementation status (2026-12-17)

- The Vercel React entry now imports the preserved original design-token, homepage, drawer, and responsive CSS files from `frontend/src/original-ui/`. A content comparison against the original Spring static assets confirmed the four CSS files and both JavaScript files (`category-sidebar.js`, `ebdp.js`) are byte-for-byte identical; React state handles the migrated drawer interaction.
- The homepage React view uses the original `ebdp-*` class system and Bootstrap 5.3.3 / Bootstrap Icons 1.11.3. The original Thymeleaf template and static files remain unchanged.
- The category drawer is wired to React state, supports Escape and backdrop closing, and restores focus to its opener.
- Homepage statistics, categories, featured technicians, per-category counts, visible reviews, active sponsored technician campaigns, and active approved partner ads are loaded from `GET /api/public/home`.
- Category drawer grouping now follows the original Thymeleaf name rules (Computer/Mobile/Television; Refrigerator; Electrical/Plumbing/Furniture; Vehicle; remaining categories).
- Sponsored campaigns and partner ads are rendered only when the API returns eligible active records. Ad clicks pass through the backend tracking endpoint; raw ad destinations remain private.
- An EN/Amharic toggle is implemented for the hero, main navigation, category directory, process steps, service modes, benefits, platform sections, and the migrated footer/navigation content. Some shared labels and dynamic server-provided content may still require translation parity.
- A Playwright smoke test checks homepage content, sponsored modules, category drawer opening, Amharic switching, mobile horizontal overflow, and the About page's API-backed statistics in CI. These checks passed on app commit `425aaf383ece4d29fec16a38f18c4888bfa9d4fb`.
- Original image files are still served from the Spring backend using `VITE_BACKEND_URL`; they have not yet been copied into Vercel's static asset tree.
- The React frontend now includes the homepage, About page, Contact information page, Technician Directory, and public Technician Profile routes using the preserved design classes. The Contact page is bilingual and links to the original Spring message form, preserving its server-side handling and CSRF protection. Directory filters and profile details/reviews use public backend APIs; profile booking hands off to Spring. Vercel SPA rewrites support direct public-route loads. The React navbar still lacks authenticated role-specific links, notifications, and logout. It is not yet a pixel-identical conversion of every Thymeleaf fragment; full visual comparison remains.
- Search and profiles use the React public routes. Login/Register links hand off to the Spring backend and preserve the selected `lang` parameter; form authentication, role dashboards, logout, and booking remain server-side so the existing session, role checks, and CSRF protection are retained. `GET /api/account/session` now returns authenticated display name, role, and unread-notification count only; a backend integration test verifies email and user ID are not exposed. Do not connect this endpoint cross-origin until credentialed CORS is restricted to the deployed frontend origin and session-cookie/CSRF behavior is verified.
- CI verification: commit `3150d24e311928141b8d9a4d9dd3f1f290894aed` passed backend compile/package, Vite production build, Maven tests, and Playwright homepage/About/Contact/Technician Directory/Profile browser and responsive smoke tests, including exact English and Amharic Login/Register handoff URLs. Commit `a2bc30be01986a5f7e482f8ae46d93ccc9078a7e` adds explicit tests that the session endpoint requires authentication and notification-read POST requests require CSRF; its Maven tests, backend compile/package, and Vite build have passed. The browser smoke job for this latest commit is still running.
- No Render or Vercel deployment has been performed.
