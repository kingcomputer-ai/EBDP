# EBDP React frontend prototype

This is a Vite + React prototype for a separate frontend. It is **not yet a complete replacement** for the original Spring Boot + Thymeleaf application. The original production UI remains in `src/main/resources/templates/` and its assets remain in `src/main/resources/static/`.

## Local development

```bash
npm ci
npm run dev
```

Create a local `.env.local` from `.env.example` if you need to point the prototype at a different backend.

## Production build

```bash
npm run build
```

Vite writes the production site to `dist/`.

## Optional Vercel preview

If you intentionally want to publish this prototype for preview, import the repository and set:

- Framework preset: Vite
- Root directory: `frontend`
- Build command: `npm run build`
- Output directory: `dist`
- Production branch: `main`

Set `VITE_BACKEND_URL` to the public HTTPS origin of the deployed Spring Boot backend, without a trailing slash. The current default in `src/App.jsx` is a fallback only; confirm the real Render service URL before publishing.

## Important limitations

- The React prototype uses a different visual design. It does not reproduce the original Thymeleaf homepage.
- Login, registration, technician search, about, and contact links still navigate to Spring Boot-rendered routes on the backend.
- Authenticated workflows have not been migrated into a secure cross-origin API.
- Do not treat this Vercel preview as a production cutover or disable Spring Security CSRF to make it work.
- Do not put database credentials, OAuth secrets, SMTP credentials, or API keys in Vercel frontend variables or source code. Only public configuration such as the backend base URL belongs here.

Keep the existing Thymeleaf UI on Render until the original pages and their behavior have been migrated and tested.
