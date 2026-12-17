# EBDP Deployment Guide

This guide describes the current deployment-ready backend and the remaining frontend work. It does not change the existing Thymeleaf templates, CSS, JavaScript, or database schema.

## 1. Backend on Render

The repository includes a multi-stage `Dockerfile` using Java 17 and the Spring Boot Maven build. Create a **Web Service** in Render connected to this repository:

- Branch: `main` (no additional branch is required)
- Root directory: repository root (leave blank)
- Runtime: Docker
- Dockerfile path: `./Dockerfile`
- Health check path: `/actuator/health`

### Environment variables

Configure these in the Render service. Never commit secrets to Git.

| Variable | Required | Value |
| --- | --- | --- |
| `DB_URL` | Yes | JDBC URL for PostgreSQL, e.g. `jdbc:postgresql://HOST:5432/DATABASE` |
| `DB_USERNAME` | Yes | PostgreSQL username |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `APP_BASE_URL` | Production | Public HTTPS URL of the Render backend |
| `MEDIA_STORAGE_DIR` | Recommended | Persistent media directory, e.g. `/var/data` |
| `GOOGLE_CLIENT_ID` | Optional | Google OAuth client ID |
| `GOOGLE_CLIENT_SECRET` | Optional | Google OAuth client secret |
| `MAIL_HOST` | Optional | SMTP host |
| `MAIL_PORT` | Optional | SMTP port (defaults to 587) |
| `MAIL_USERNAME` | Optional | SMTP username |
| `MAIL_PASSWORD` | Optional | SMTP password |
| `OPENAI_API_KEY` | Optional | API key, only if AI image features are enabled |
| `CORS_ALLOWED_ORIGINS` | Optional | Comma-separated trusted origins for the currently supported public API |

Render supplies `PORT`; the application already reads it and defaults to 8080 locally.

### PostgreSQL and persistent media

Use the PostgreSQL database that contains the intended EBDP data. Use the database's internal connection details when the service and database are in the same Render region. Do not create a second database or change credentials unless intended.

The application has Flyway migrations enabled and currently sets Hibernate `ddl-auto=update`. Back up the database and review migration/schema state before the first production deployment.

If users upload profile images or create AI media, attach a Render persistent disk to the web service with mount path `/var/data`, then set `MEDIA_STORAGE_DIR=/var/data`. Without a persistent disk, files on the service filesystem can be lost when the instance is replaced or redeployed.

If Google OAuth is enabled, add this authorized redirect URI in Google Cloud:
`https://YOUR-RENDER-HOST/login/oauth2/code/google`.

### First deployment checks

1. Confirm the Docker build and startup complete.
2. Confirm the database connection and Flyway migrations succeed.
3. Open `https://YOUR-RENDER-HOST/actuator/health` and verify a healthy response.
4. Open the root URL and verify the Thymeleaf homepage, CSS, JavaScript, and images load.
5. Test registration, login, logout, and role-specific routes.

## 2. Frontend on Vercel — not ready for complete cutover

**The repository is not yet ready for a complete Vercel frontend deployment.**

The original UI is rendered by Thymeleaf templates under `src/main/resources/templates/`. Vercel does not run those templates or Spring MVC controllers. The repository also contains a separate `frontend/` React/Vite project, but it still links back to server-rendered backend pages and is not a complete replacement for the original application.

To preserve the original design, the Thymeleaf pages must be migrated into static/client-rendered pages while retaining the existing CSS, JavaScript behavior, and image assets. Server-rendered values, login/session behavior, role-specific pages, forms, and protected workflows need compatible backend API interactions. The public JSON API currently includes `GET /api/public/home` (homepage stats, featured technicians, and categories), `GET /api/public/categories`, and `GET /api/public/technicians`. The separate React/Vite prototype now prefers the combined homepage endpoint and falls back to the two older public endpoints for compatibility. Authenticated workflows are not yet a complete cross-origin API.

Current Spring Security uses form login, server sessions, and CSRF protection. Current CORS mappings are limited to `/api/public/**` and the health endpoint. Do not disable CSRF or enable wildcard credentialed CORS as a shortcut.

Vercel configuration for the existing prototype, if you intentionally want a non-production preview, is: Root Directory `frontend`, Framework Preset `Vite`, Build Command `npm run build`, Output Directory `dist`, and environment variable `VITE_BACKEND_URL` set to the Render HTTPS origin (for example `https://YOUR-RENDER-HOST`, with no trailing slash). This preview is a separate simplified design, not the original Thymeleaf UI, and several links still lead to backend-rendered pages. Do not use it as the production cutover or describe it as preserving the original design.

## 3. Safe deployment sequence

1. Back up the existing PostgreSQL database.
2. Deploy and verify the Spring Boot backend on Render.
3. Keep the existing Thymeleaf UI running on Render while the Vercel frontend migration is developed.
4. Migrate the original pages and interactions without replacing the existing visual design.
5. Implement and test required API endpoints and a secure cross-origin authentication strategy.
6. Configure Vercel only after the standalone frontend build and its user workflows are complete; set its backend API base URL to the Render HTTPS origin.

Never commit database passwords, OAuth secrets, SMTP credentials, or API keys to the repository.
