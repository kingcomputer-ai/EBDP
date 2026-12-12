# Ethiopian Business Digital Platform (EBDP)

## Debre Birhan Smart Repair Service Management System

**Project location:** Debre Birhan, Amhara, Ethiopia  
**Backend:** Java 17, Spring Boot 3.2.5, Spring MVC, Spring Security, Spring Data JPA  
**Frontend:** HTML, CSS, JavaScript, Bootstrap 5  
**Database:** MySQL 8+ (H2 is included for automated tests)

## 1. Project purpose

EBDP is being developed as a digital repair-service management system. It helps customers submit repair requests and coordinate with verified technicians. It is not a product marketplace or general business directory.

Supported repair categories include computer/laptop, mobile phone, TV/electronics, refrigerator/washing machine, electrical, plumbing, vehicle/motorcycle, furniture, and other repair work.

Two service modes are supported:

- **Home service:** the customer provides the service address.
- **Workshop service:** the customer identifies the workshop.

## 2. Roles

| Role | Main responsibilities |
|---|---|
| Customer | Register/login, manage repair requests, search verified technicians, confirm estimates, view appointments, message the assigned technician, review completed work, and submit complaints. |
| Technician | Maintain a service profile, wait for administrator verification, search available requests, accept/release work, send estimates, manage repair progress, view appointments/reviews, and message customers. |
| Administrator | Verify/revoke technicians and review/update customer complaints. |

A technician must be enabled and verified before accessing repair requests. Unassigned technicians receive only a public summary; private service-location details are provided only for requests assigned to that technician.

## 3. Current repair-request workflow

1. A customer submits a repair request. The request starts with status `PENDING`.
2. An enabled, verified technician can view available requests and accept one.
3. The assigned technician submits an estimate. The status becomes `ESTIMATE_SENT`.
4. The customer accepts the estimate (`CUSTOMER_CONFIRMED`) or declines it (`CANCELLED`).

After the customer confirms, an appointment record is created (using the requested date when provided). The assigned technician can start work (`IN_PROGRESS`) and mark it completed (`COMPLETED`); appointment status follows the repair status. Customers can review a completed repair once; reviews remain hidden from customer search until approved by an administrator. Customers can also submit complaints. Customer and assigned technician can exchange messages on that repair. A technician profile is searchable by customers only after admin verification.

## 4. Technology

- Java 17
- Spring Boot 3.2.5
- Spring Web / MVC
- Spring Security with role-based authorization
- Spring Data JPA / Hibernate
- MySQL Connector/J
- Bean Validation
- HTML5, CSS3, JavaScript (ES6), Bootstrap 5
- Maven

Passwords are stored using BCrypt. Authentication uses a server-side HTTP session.

## 5. Repository structure

```
EBDP/
├── .github/workflows/       # CI checks
├── database/                # Current repair-service MySQL schema
├── docs/                    # Project documentation
├── ebdp-backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ebdp/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── model/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       └── resources/
│           ├── application.properties
│           └── static/
└── ebdp-frontend/           # Standalone frontend copy
```

## 6. Backend configuration

The backend reads database settings from environment variables:

| Variable | Default |
|---|---|
| `PORT` | `8080` |
| `DB_URL` | `jdbc:mysql://localhost:3306/ebdp_repair?createDatabaseIfNotExist=true...` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | empty |
| `COOKIE_SECURE` | `false` |
| `ADMIN_USERNAME` | unset; optional first-run admin bootstrap |
| `ADMIN_EMAIL` | unset; optional first-run admin bootstrap |
| `ADMIN_PASSWORD` | unset; must be at least 12 characters to bootstrap admin |

The current schema reference is `database/repair_service_schema.sql`. For a local MySQL setup, you can apply it with the MySQL client or create the database first:

```sql
CREATE DATABASE ebdp_repair CHARACTER SET utf8mb4;
```

Then configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for your environment. Do not commit real credentials to the repository. The optional bootstrap admin is created only when all three `ADMIN_*` variables are supplied; no demo password is shipped in the login page or source. Hibernate is currently configured with `ddl-auto=update`; production deployments should use reviewed schema migrations and backups.

## 7. Main API routes

### Authentication
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `PUT /api/auth/profile`
- `PUT /api/auth/change-password`
- `POST /api/auth/logout`

### Customer repair requests
- `POST /api/customer/repair-requests` (optional `technicianId` to request a specific verified technician)
- `GET /api/customer/repair-requests`
- `GET /api/customer/repair-requests/{requestId}`
- `POST /api/customer/repair-requests/{requestId}/cancel` (before work starts)
- `POST /api/customer/repair-requests/{requestId}/estimate-response`

The estimate-response body is JSON: `{"accepted": true}` or `{"accepted": false}`. If a customer selects a technician, that technician must still accept the assigned request before estimating or starting work.

### Customer discovery, appointments, reviews, complaints and messages
- `GET /api/customer/technicians?query=&specialization=&area=`
- `GET /api/customer/technicians/{technicianId}/reviews`
- `GET /api/customer/appointments`
- `POST /api/customer/repair-requests/{requestId}/review` (completed repairs only; one review per repair)
- `POST /api/customer/repair-requests/{requestId}/complaints`
- `GET /api/customer/complaints`
- `GET /api/customer/payments`
- `POST /api/customer/repair-requests/{requestId}/payments` (records a payment for admin review; does not move money)
- `GET /api/customer/repair-requests/{requestId}/messages`
- `POST /api/customer/repair-requests/{requestId}/messages`

### Technician profile, appointments, reviews and messages
- `GET /api/technician/profile`
- `PUT /api/technician/profile`
- `GET /api/technician/appointments`
- `GET /api/technician/reviews`
- `GET /api/technician/repair-requests/{requestId}/messages`
- `POST /api/technician/repair-requests/{requestId}/messages`

### Technician repair requests
- `GET /api/technician/repair-requests/available`
- `GET /api/technician/repair-requests/assigned`
- `POST /api/technician/repair-requests/{requestId}/accept`
- `POST /api/technician/repair-requests/{requestId}/reject`
- `POST /api/technician/repair-requests/{requestId}/estimate`
- `POST /api/technician/repair-requests/{requestId}/start` (only after customer estimate confirmation)
- `POST /api/technician/repair-requests/{requestId}/complete` (only while work is in progress)

### Administrator
- `GET /api/admin/technicians/pending`
- `PUT /api/admin/technicians/{technicianId}/verify`
- `PUT /api/admin/technicians/{technicianId}/unverify`
- `GET /api/admin/technicians/verified`
- `GET /api/admin/complaints`
- `PUT /api/admin/complaints/{id}`
- `GET /api/admin/repair-reviews/pending`
- `PUT /api/admin/repair-reviews/{reviewId}/moderation`
- `GET /api/admin/payments`
- `PUT /api/admin/payments/{id}` (confirm or reject a submitted record)
- `GET /api/admin/repair-stats`
- `GET /api/admin/reports/repair-requests.csv` (administrator CSV export)
- `GET /api/admin/reports/payments.csv` (administrator CSV export)
- `GET /api/admin/users`
- `PUT /api/admin/users/{id}/toggle-status`

## 8. Dashboard

The repair dashboard is available in the backend static resources at:

`/repair-dashboard.html`

The standalone frontend copy is `ebdp-frontend/repair-dashboard.html`. The dashboard expects to be served from the same origin as the backend API so the session cookie is sent with requests.

## 9. Build and automated checks

The repository's GitHub Actions workflow runs the backend Maven verification and frontend JavaScript syntax checks.

To run the backend build in a Java 17 + Maven environment:

```bash
cd ebdp-backend
mvn verify
```

A successful CI build confirms compilation and the automated checks configured in the workflow. It does not by itself prove that a live MySQL server, production deployment, or every end-to-end user journey has been tested.

## 10. Development status

The earlier Business Directory controllers, services, entities, repositories, DTOs, and SQL scripts have been removed from the active backend. Legacy directory/dashboard HTML pages redirect to the repair dashboard. If an existing MySQL database was previously used by the old directory app, `ddl-auto=update` will not automatically drop old tables; back up the database and remove obsolete tables only after confirming they are no longer needed. The repair-request workflow, technician profiles and customer search, appointment records, repair messaging, post-completion reviews, complaint handling, technician verification, and role-based dashboards are implemented in the current codebase. In-app notifications are created for new requests and key estimate/workflow events. Payment records support customer submission and admin confirmation/rejection only; no real payment gateway or money transfer is connected. The administrator dashboard includes repair statistics, technician verification, user enable/disable controls, complaint resolution, review moderation, and payment-record review. Advanced exportable reports, cleanup of unused legacy backend directory classes/SQL, and full end-to-end testing against a configured MySQL deployment remain outstanding.

## 10. Deployment

### Backend on Render

1. Sign in to Render and choose **New → Blueprint**.
2. Connect this GitHub repository and select the `main` branch. Render reads the root `render.yaml` file and creates the `ebdp-backend` Docker web service.
3. Create or select an external **MySQL 8** database. Render's blueprint intentionally does not create a MySQL database.
4. In the Render service environment, set:
   - `DB_URL`: full JDBC URL, for example `jdbc:mysql://HOST:3306/ebdp_repair?useSSL=true&serverTimezone=Africa/Addis_Ababa`
   - `DB_USERNAME`: database username
   - `DB_PASSWORD`: database password
   - `COOKIE_SECURE`: `true`
5. Wait for the Docker build and service deployment to finish. The expected backend host is `https://ebdp-backend.onrender.com`, matching the frontend proxy configuration.

Keep database credentials private. Do not commit them to this repository.

### Frontend on Vercel

1. Sign in to Vercel and import this GitHub repository.
2. Set **Root Directory** to `ebdp-frontend`.
3. Deploy as a static site; no framework build command is required. The existing `vercel.json` forwards `/api/*` requests to the Render backend.
4. Confirm the Render service is deployed at the expected hostname before testing login, registration, and dashboard requests.

### Deployment notes

- The Vercel rewrite keeps browser API calls on the Vercel origin while proxying them to Render, so the session cookie can be used by the frontend without enabling cross-origin browser requests.
- If the Render service name or hostname is changed, update `ebdp-frontend/vercel.json` to match it and redeploy Vercel.
- Hibernate uses `ddl-auto=update`; back up any existing database before deploying schema changes.
- A successful GitHub Actions build does not by itself mean the Render and Vercel services have been created or deployed. Those steps require connecting the repository to the user's Render and Vercel accounts and supplying database credentials.
