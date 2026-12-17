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
- Root directory: `frontend`
- Build command: `npm run build`
- Output directory: `dist`
- Production branch: `main`
- Environment variable: `VITE_BACKEND_URL` = public HTTPS origin of the deployed Spring Boot backend, without a trailing slash.

Do not deploy with the local fallback. A real Render backend URL and matching backend CORS origin must be configured first.

## Migration status

- The Vercel homepage now uses the preserved original `ebdp-*` design CSS, design tokens, responsive styles, Bootstrap 5.3.3, and Bootstrap Icons 1.11.3.
- Homepage statistics, categories, and featured technician data come from `GET /api/public/home`.
- The category drawer has open/close, backdrop, Escape, and focus-return behavior.
- Homepage imagery is currently requested from the Spring backend; image files have not yet been moved to Vercel's static assets.
- The React frontend includes the homepage and an `/about` route using the preserved design classes. Category counts, customer reviews, sponsored campaigns, partner ads, and About page statistics are connected; full visual and translation parity still require verification.
- Search, technician profiles, contact form submission, registration, login, and booking still route to the Spring backend. This deliberately retains the existing Spring Security session and CSRF behavior.
- The latest completed homepage CI run passed backend packaging, Vite production build, and Playwright browser/responsive smoke tests. The newest run adds an About route assertion and is still pending; Maven tests have also passed on the previous code baseline.

## Security and cutover

- Do not disable CSRF, weaken role checks, or enable permissive credentialed CORS.
- Do not place database credentials, OAuth secrets, SMTP credentials, or API keys in Vercel frontend variables or source code.
- Keep authenticated workflows on the Spring backend until a session-aware migration is designed and tested.
- Do not point the production domain at this frontend until visual regression, functional, and security acceptance checks pass.

No Render or Vercel deployment has been performed yet.
