# EBDP React frontend — original homepage migration in progress

This Vite + React frontend is being used to migrate the original public homepage to Vercel while preserving the existing EBDP design system. The original Spring Boot + Thymeleaf application remains the production UI and source of truth until migration and acceptance checks are complete.

## Local development

```bash
npm ci
npm run dev
```

Set `VITE_BACKEND_URL` in `.env.local` to the Spring Boot backend origin. For local development the app falls back to `http://localhost:8080`.

## Production build

```bash
npm run build
```

Vite writes the production site to `dist/`.

## Vercel preview configuration

- Framework preset: Vite
- `vercel.json` rewrites public React routes such as `/about` and `/technicians` to `index.html` so direct links and refreshes resolve in the SPA.
- Root directory: `frontend`
- Build command: `npm run build`
- Output directory: `dist`
- Production branch: `main`
- Environment variable: `VITE_BACKEND_URL` = public HTTPS origin of the deployed Spring Boot backend, without a trailing slash.

Do not deploy with the local fallback. A real Render backend URL and matching backend CORS origin must be configured first.

## Migration status

- The Vercel homepage now uses the preserved original `ebdp-*` design CSS, design tokens, responsive styles, Bootstrap 5.3.3, and Bootstrap Icons 1.11.3. The copied `tokens.css`, `style.css`, `category-sidebar.css`, `responsive.css`, `category-sidebar.js`, and `ebdp.js` were compared against the original Spring static assets and are byte-for-byte identical; React currently owns the interactive drawer behavior.
- Homepage statistics, categories, and featured technician data come from `GET /api/public/home`.
- The category drawer has open/close, backdrop, Escape, and focus-return behavior.
- Homepage imagery is currently requested from the Spring backend; image files have not yet been moved to Vercel's static assets.
- The React frontend includes the homepage, `/about`, `/contact`, `/technicians`, and `/technicians/:id` routes using the preserved design classes. Directory filters and profile details/reviews use public backend APIs; the profile's secure booking handoff returns to the Spring page. The Contact page is bilingual and provides contact information; its message-form handoff opens the original Spring page to preserve server-side form handling and CSRF protection. Full visual and translation parity remain to be verified.
- Technician directory search and public technician profile details/reviews now run in React through public APIs. Contact details are displayed in React, while message submission, secure booking, registration, and login still use the Spring backend. React Login/Register links preserve the selected English/Amharic language when handing off to Spring. The backend now exposes an authenticated `GET /api/account/session` response containing only display name, role, and unread-notification count, with an integration test that checks private email and user ID are absent. This endpoint is not yet connected to React: cross-origin session cookies, explicit CORS origins, and CSRF-safe actions must be configured and tested before role-specific React links, notifications, or logout are enabled.
- CI verification: commit `3150d24e311928141b8d9a4d9dd3f1f290894aed` passed Maven tests, backend packaging, Vite production build, and Playwright homepage/About/Contact/Technician Directory/Profile browser tests, including English/Amharic Login/Register handoff URLs and mobile layout. Commit `a2bc30be01986a5f7e482f8ae46d93ccc9078a7e` adds tests for unauthenticated session access and CSRF protection on notification-read POST requests; its Maven tests, backend packaging, and Vite build have passed, while its browser smoke job is still running.

## Security and cutover

- Do not disable CSRF, weaken role checks, or enable permissive credentialed CORS.
- Do not place database credentials, OAuth secrets, SMTP credentials, or API keys in Vercel frontend variables or source code.
- Keep authenticated workflows on the Spring backend until a session-aware migration is designed and tested.
- Do not point the production domain at this frontend until visual regression, functional, and security acceptance checks pass.

No Render or Vercel deployment has been performed yet.
