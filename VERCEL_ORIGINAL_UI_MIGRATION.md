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

The existing Thymeleaf homepage uses additional server-rendered data not yet exposed by this endpoint:
- per-category technician counts (`sidebarCategoryCounts`)
- recent visible customer reviews (`recentReviews`)
- active sponsored technician listings (`featuredListings`)
- active approved homepage ads (`homeAds`)

It also uses translated message keys and Spring Security-aware navigation. Those behaviors must be deliberately replaced or kept on the Spring backend before a Vercel cutover.

## Migration sequence

1. Preserve the existing template, CSS, JS, and image files as the visual source of truth. Do not restyle or replace them with the current React prototype.
2. Copy the required static assets into the Vercel frontend's public asset tree with their paths and filenames intact. Use the existing Bootstrap and icon versions initially.
3. Convert the homepage template into a Vercel-renderable page by removing only Thymeleaf attributes and replacing server expressions with escaped API data. Keep the original class names and DOM hierarchy.
4. Implement the category drawer, category filtering, locale switching, and responsive navigation using the existing behavior and markup.
5. Extend the public API only for data the page actually needs. Keep ad click tracking and destination validation on the backend; do not expose ad destinations as arbitrary client redirects.
6. Verify mobile/desktop screenshots against the current Render homepage, test empty/loading/error states, and verify every link and search query.
7. Migrate technician directory/profile and public about/contact/auth pages before changing the Vercel domain routing. Authenticated dashboards and forms require a separate session/CSRF-aware plan.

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
- [ ] Reviews, category counts, sponsored listings, and ads are either supported correctly or intentionally omitted with product approval.
- [ ] EN/Amharic switching is functional.
- [ ] No broken image, CSS, JS, or font requests on the Vercel domain.
- [ ] Search, login, registration, logout, and protected links retain backend security guarantees.
- [ ] Mobile and desktop visual regression checks pass before cutover.


## Current implementation status (2026-12-17)

- The Vercel React entry now imports the preserved original design-token, homepage, drawer, and responsive CSS files from `frontend/src/original-ui/`.
- The homepage React view uses the original `ebdp-*` class system and Bootstrap 5.3.3 / Bootstrap Icons 1.11.3. The original Thymeleaf template and static files remain unchanged.
- The category drawer is wired to React state, supports Escape and backdrop closing, and restores focus to its opener.
- Homepage statistics, categories, and featured technician cards are loaded from `GET /api/public/home`.
- Original image files are still served from the Spring backend using `VITE_BACKEND_URL`; they have not yet been copied into Vercel's static asset tree.
- The React page is an initial port of the homepage structure, not yet a pixel-identical conversion of every Thymeleaf fragment. The shared Thymeleaf navbar/footer, translated message bundles, category technician counts, recent reviews, sponsored technician campaigns, and approved partner ads still need proper migration.
- Search, profiles, registration, login, and booking links currently route back to the Spring backend. This intentionally preserves the existing authentication and CSRF protections.
- Latest GitHub Actions run for commit `5ede596da7fcc0590fa18e3648349c51d04fad46`: Vite production build PASS, backend Maven package PASS, Maven tests PASS. The later small drawer/default-backend correction is a subsequent commit and should receive its own validation run.
- No Render or Vercel deployment has been performed.
