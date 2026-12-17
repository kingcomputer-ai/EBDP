# EBDP Deployment Guide

This guide describes the current deployment-ready backend and the remaining frontend work. It does not change the existing Thymeleaf templates, CSS, JavaScript, or database schema.

## 1. Backend on Render

The repository already includes a multi-stage `Dockerfile` using Java 17 and the Spring Boot Maven build. Create a **Web Service** in Render connected to this repository:

- Branch: `main`
- Root directory: repository root (leave blank)
- Runtime: Docker
- Dockerfile path: `./Dockerfile`
- Health check path: `/actuator/health`

Configure these environment variables in the Render service:

| Variable | Required | Value |
| --- | --- | --- |
| `DB_URL` | Yes | JDBC URL for the existing PostgreSQL database, e.g. `jdbc:postgresql://HOST:5432/DATABASE` |
| `DB_USERNAME` | Yes | PostgreSQL username |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `APP_BASE_URL` | Yes for production links | Public HTTPS URL of the Render backend |
| `MEDIA_STORAGE_DIR` | Recommended | `/var/data` when a persistent disk is mounted there |
| `GOOGLE_CLIENT_ID` | Optional | Google OAuth client ID |
| `GOOGLE_CLIENT_SECRET` | Optional | Google OAuth client secret |
| `MAIL_HOST` | Optional | SMTP host |
| `MAIL_PORT` | Optional | SMTP port (defaults to 587) |
| `MAIL_USERNAME` | Optional | SMTP username |
| `MAIL_PASSWORD` | Optional | SMTP password |
| `OPENAI_API_KEY` | Optional | OpenAI API key, only if AI image features are enabled |
| `CORS_ALLOWED_ORIGINS` | Optional | Comma-separated trusted origins for the currently supported public API, not a replacement for authenticated API/CORS work |

Render supplies `PORT`; the application already reads it and defaults to 8080 locally.

### Persistent uploaded media

If users upload profile images or create AI media, attach a Render persistent disk to the web service with mount path `/var/data`, then set `MEDIA_STORAGE_DIR=/var/data`. Without a persistent disk, files on the service filesystem can be lost when the instance is replaced or redeployed.

### Database caution

Use the PostgreSQL database that already contains the intended EBDP data. Do not create a second database or change database credentials unless that is intentional. The application has Flyway migrations configured; review migration status and take a backup before the first production deployment. The current JPA setting is `spring.jpa.hibernate.ddl-auto=update`, so verify the production schema before deploying.

## 2. Frontend on Vercel — current status

**The repository is not yet ready for a complete Vercel frontend deployment.**

The original UI is rendered by Thymeleaf templates under `src/main/resources/templates/`. Vercel does not run those templates or Spring MVC controllers. The repository also contains a separate `frontend/` React/Vite project, but its README and routes show that it still links back to server-rendered backend pages; it is not currently a full replacement for the original application.

To meet the requirement of keeping the original design, the Thymeleaf pages must be migrated into static HTML/CSS/JavaScript (or a frontend framework) while preserving the existing styles and assets. Server-rendered values, login/session behavior, role-specific pages, forms, and protected workflows must be replaced with compatible backend API interactions. The current public API alone does not cover all of those workflows.

Do not point Vercel at the existing `frontend/` folder and treat that as a finished deployment. Doing so would publish an incomplete frontend and could break navigation and user workflows.

## 3. Safe deployment sequence

1. Back up the existing PostgreSQL database.
2. Deploy and verify the Spring Boot backend on Render using the settings above.
3. Verify `https://YOUR-RENDER-HOST/actuator/health` reports a healthy status.
4. Migrate the original Thymeleaf pages and interactions without replacing the existing CSS design.
5. Add and test the required API endpoints and authentication/CORS behavior.
6. Only then configure Vercel to deploy the completed frontend, setting its backend API base URL to the Render HTTPS origin.

Never commit database passwords, OAuth secrets, SMTP credentials, or API keys to the repository.
