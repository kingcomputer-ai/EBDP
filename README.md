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
| Customer | Register/login, submit repair requests, view only their own requests, and accept or decline an estimate. |
| Technician | Register/login, wait for administrator verification, view available requests after verification, accept/reject assigned work, and submit an estimate. |
| Administrator | Review pending technician accounts and verify or revoke technician verification. |

A technician must be enabled and verified before accessing repair requests. Unassigned technicians receive only a public summary; private service-location details are provided only for requests assigned to that technician.

## 3. Current repair-request workflow

1. A customer submits a repair request. The request starts with status `PENDING`.
2. An enabled, verified technician can view available requests and accept one.
3. The assigned technician submits an estimate. The status becomes `ESTIMATE_SENT`.
4. The customer accepts the estimate (`CUSTOMER_CONFIRMED`) or declines it (`CANCELLED`).

After the customer confirms, the assigned technician can start work (`IN_PROGRESS`) and then mark it completed (`COMPLETED`). The backend validates both transitions. Other features such as appointments, messaging, notifications, reviews, complaints, payments, and reports remain under development.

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
├── database/                # Legacy SQL files; review before using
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

For a local MySQL setup, create the database:

```sql
CREATE DATABASE ebdp_repair CHARACTER SET utf8mb4;
```

Then configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for your environment. Do not commit real credentials to the repository. Hibernate is currently configured with `ddl-auto=update`; production deployments should use reviewed schema migrations and backups.

## 7. Main API routes

### Authentication
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `PUT /api/auth/profile`
- `PUT /api/auth/change-password`
- `POST /api/auth/logout`

### Customer repair requests
- `POST /api/customer/repair-requests`
- `GET /api/customer/repair-requests`
- `GET /api/customer/repair-requests/{requestId}`
- `POST /api/customer/repair-requests/{requestId}/estimate-response`

The estimate-response body is JSON: `{"accepted": true}` or `{"accepted": false}`.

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

The repository is being migrated from its earlier Business Directory implementation to the repair-service scope. Some legacy directory files and SQL scripts remain while their dependencies are reviewed and replaced. The repair-request APIs, technician verification endpoints, and role-based dashboard are present; additional modules such as full technician profiles, messaging, notifications, reviews, complaints, payments, reports, and complete appointment/status management remain to be implemented and tested.

