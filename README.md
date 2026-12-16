# EBDP — Debre Berhan Smart Repair Service Management System

A full-stack Java 17 + Spring Boot 3 + Spring Security + Spring Data JPA + Thymeleaf + Bootstrap 5 web application connecting customers, verified repair technicians, and administrators in Debre Berhan.

## Quick Run (Zero Setup — Built-in H2 MySQL-Compatible Database)

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```
Then open: `http://localhost:8080`

## Run with MySQL (Production / Report Default)

1. Start MySQL on `localhost:3306` (default username `root`, empty password — or update `src/main/resources/application.properties`).
2. Run:
   ```powershell
   mvn spring-boot:run
   ```
   Spring Boot automatically creates `ebdp_db` and seeds the 9 repair categories and demo accounts on first launch.

## Demo Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| **Customer** | `customer@ebdp.et` | `customer123` |
| **Verified Technician 1** | `tech1@ebdp.et` | `tech123` |
| **Verified Technician 2** | `tech2@ebdp.et` | `tech123` |
| **Pending Technician** | `pending@ebdp.et` | `tech123` |
| **Administrator** | `admin@ebdp.et` | `admin123` |
| **Platform Owner** | `owner@ebdp.et` | `owner123` |

## Environment Variables (Google OAuth, Email, & Payment Gateways)
Never hardcode credentials in source files. Set these environment variables in production:

- **Google OAuth 2.0**:
  - `GOOGLE_CLIENT_ID` & `GOOGLE_CLIENT_SECRET`
  - In Google Cloud Console -> *APIs & Services* -> *Credentials* -> *OAuth 2.0 Client ID*:
    - Authorized JavaScript origin: `http://localhost:8080`
    - Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
- **SMTP Email (Verification & Password Reset)**:
  - `MAIL_HOST`, `MAIL_PORT` (default `587`), `MAIL_USERNAME`, `MAIL_PASSWORD`, `APP_BASE_URL`
- **Payment Gateways (Telebirr / CBE Birr)**:
  - `TELEBIRR_MERCHANT_ID`, `TELEBIRR_API_KEY`
  - `CBE_BIRR_MERCHANT_ID`, `CBE_BIRR_API_KEY`
  - *(When merchant credentials are not set, only the clearly labeled Sandbox test mode can confirm test payments.)*

## Run Automated Tests
```powershell
mvn test
```

## Persistent Media Storage (Render)

Profile photos and AI-generated images/GIFs are stored under the directory configured by `MEDIA_STORAGE_DIR`. The default `uploads/media` directory is suitable for local development, but files on a Render service's ordinary filesystem are not durable across replacement or redeployment.

To retain uploaded and generated media in production:

1. Attach a persistent disk to the existing `ebdp-backend` Render web service (do not create or replace the existing PostgreSQL database).
2. Set the disk mount path to `/var/data`.
3. Add the environment variable `MEDIA_STORAGE_DIR=/var/data` to the existing backend service.
4. Save the service configuration. Confirm the disk is mounted before relying on persistent media uploads.

This application setting only changes where media files are stored; it does not alter database connection settings or database contents. Do not put database passwords, OAuth secrets, or API keys in this README.
