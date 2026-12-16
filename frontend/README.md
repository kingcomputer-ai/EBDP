# EBDP React frontend

This folder contains the Vite + React frontend deployed separately from the Spring Boot application.

## Local development

```bash
npm install
npm run dev
```

## Production build

```bash
npm run build
```

Vite writes the production site to `dist/`.

## Vercel

Import the `kingcomputer-ai/EBDP` GitHub repository and set:

- Framework preset: Vite
- Root directory: `frontend`
- Build command: `npm run build`
- Output directory: `dist`
- Production branch: `main`

Add this environment variable if you want to change the backend URL:

- `VITE_BACKEND_URL=https://ebdp-backend-production.onrender.com`

The frontend currently links to the existing Spring Boot routes for login, registration, technician search, about, and contact. Those pages continue to run on Render and use the existing Render PostgreSQL database. The React landing page itself does not connect directly to PostgreSQL.

Do not put database credentials in Vercel or in frontend source code.
