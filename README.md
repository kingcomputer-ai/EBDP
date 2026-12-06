# Ethiopian Business Digital Platform (EBDP)
## Debre Birhan, Amhara Region, Ethiopia
**Advanced Programming (CoSc3053) Final-Year Project**
**Debre Birhan University &bull; College of Computing &bull; Department of Computer Science**

---

## 📌 Project Overview
The **Ethiopian Business Digital Platform (EBDP)** is a full-stack web platform built for **Debre Birhan, Ethiopia**, to connect residents and university students with trusted local service providers (electricians, plumbers, computer/mobile repair technicians, printing centers, private tutors, carpenters, tailors, and garages).

The system enforces strict multi-role access control, business submission verification workflows, customer reviews and rating integrity, and administrative moderation.

---

## 🛠️ Technology Stack
- **Backend**: Java 17+, Spring Boot 3.2.5 (Spring MVC, Spring Security 6, Spring Data JPA, Hibernate, Jakarta Validation)
- **Database**: MySQL 8.0+ (with optional H2 in-memory testing profile)
- **Frontend**: HTML5, CSS3, JavaScript (ES6+), Bootstrap 5.3, Bootstrap Icons
- **Security**: BCrypt password hashing, session-based authentication, role-based authorization (RBAC)

---

## 👥 User Roles & Permissions

| Role | Permissions & Features |
|---|---|
| **Customer** | Register & login; browse and search approved businesses; view business profiles, services & pricing; submit reviews & 1–5 star ratings (1 per business); manage reviews in Customer Dashboard; **Account Settings** (update profile, change password, notification preferences); logout. |
| **Business Owner** | Register & login; register business profile (BR1: automatically submitted as `PENDING`); manage profile; add, edit, and delete services with prices; view customer feedback; resubmit rejected businesses (BR8); **Owner & Business Settings** (update contact info, change password, business notification preferences, default hours); logout. |
| **Administrator** | Admin Dashboard with statistics; review business submissions; approve or reject requests with feedback; manage user accounts (enable/disable); manage service categories (add, edit, delete); generate reports; **Platform Settings** (customize platform title, city, support contact, toggle BR1 approval requirement, toggle BR3 duplicate reviews limit, admin password change, and 1-click demo reset); logout. |
| **Guest / Public** | Search and browse approved businesses and categories; view service offerings and customer reviews; registration required to post reviews or register businesses. |

---

## 🔑 Pre-Configured Demo Accounts

For examination, grading, and demonstration, the platform includes pre-seeded demo accounts:

| Role | Username | Email | Password | Pre-loaded Data |
|---|---|---|---|---|
| **Administrator** | `admin` | `admin@ebdp.et` | `admin123` | Master admin with full platform access |
| **Business Owner** | `abebe_owner` | `abebe@gmail.com` | `owner123` | Owns *Debre Birhan Tech Solutions* & *Semien Light* |
| **Business Owner** | `tigist_owner` | `tigist@gmail.com` | `owner123` | Owns *Taffese Printing Center* & *Selam Plumbing* |
| **Customer** | `kebede_cust` | `kebede@gmail.com` | `cust123` | Customer with reviews submitted |
| **Customer** | `almaz_cust` | `almaz@gmail.com` | `cust123` | Customer with reviews submitted |

> **Tip**: The login page (`pages/login.html`) has **1-click quick autofill buttons** for Admin, Business Owner, and Customer.

---

## 📁 Project Directory Structure
```
EBDP/
├── database/
│   ├── schema.sql                 # Complete MySQL DDL & seed data (DBU Section 3.12 & Appendix A)
│   └── ebdp_schema.sql            # Extended schema backup
├── ebdp-backend/
│   ├── pom.xml                    # Maven configuration (Spring Boot 3.2.5, JPA, Security, MySQL, H2)
│   ├── src/main/java/com/ebdp/
│   │   ├── EbdpApplication.java   # Spring Boot Main Entry Point
│   │   ├── config/
│   │   │   ├── SecurityConfig.java    # Spring Security 6 RBAC & session configuration
│   │   │   ├── WebMvcConfig.java      # CORS and static resource handler
│   │   │   └── DataInitializer.java   # Auto-seeds default data if tables are empty
│   │   ├── controller/
│   │   │   ├── AuthController.java     # /api/auth (register, login, me, logout)
│   │   │   ├── BusinessController.java # /api/businesses (public search, filter, details)
│   │   │   ├── CategoryController.java # /api/categories (public categories list)
│   │   │   ├── CustomerController.java # /api/customer (reviews, ratings)
│   │   │   ├── OwnerController.java    # /api/owner (manage businesses & services)
│   │   │   └── AdminController.java    # /api/admin (stats, approvals, users, categories, reports)
│   │   ├── dto/                   # Data Transfer Objects (Login, Register, Business, Review, etc.)
│   │   ├── model/                 # JPA Entities: User, Business, Category, ServiceItem, Review, Role, BusinessStatus
│   │   ├── repository/            # Spring Data JPA Repositories
│   │   ├── security/              # UserDetails & CustomUserDetailsService
│   │   └── service/               # Business Logic: UserService, BusinessService, CategoryService, ReviewService
│   └── src/main/resources/
│       ├── application.properties    # MySQL datasource configuration
│       ├── application-h2.properties # In-memory H2 profile for zero-setup demo
│       └── static/                   # Embedded Frontend (served directly by Spring Boot)
└── ebdp-frontend/                     # Standalone Frontend copy
    ├── index.html                    # Home page with hero search & featured businesses
    ├── css/style.css                 # Custom styling with Ethiopian green & gold theme
    ├── js/
    │   ├── api.js                    # Centralized API fetch client
    │   ├── auth.js                   # Session and dynamic navbar management
    │   └── main.js                   # Utilities, toasts, star rating renderer
    └── pages/
        ├── businesses.html           # Search & filter directory
        ├── business-details.html     # Details, service packages & customer review submission
        ├── login.html                # Login page with demo autofill buttons
        ├── register.html             # Customer / Owner registration
        ├── customer-dashboard.html   # Customer portal (my reviews, ratings)
        ├── owner-dashboard.html      # Owner portal (register business, manage services, reviews)
        └── admin-dashboard.html      # Admin portal (verifications, users, categories, reports)
```

---

## 🚀 How to Run the Project

### Option A: Running with Apache NetBeans (Recommended for DBU)
1. Launch **Apache NetBeans**.
2. Go to **File -> Open Project...**.
3. Navigate to `01 PROJECTS\EBDP\ebdp-backend` and click **Open Project**.
4. NetBeans will automatically detect the Maven project.
5. In MySQL Workbench or MySQL Command Line, create the database:
   ```sql
   CREATE DATABASE ebdp CHARACTER SET utf8mb4;
   ```
   *(Optional: You can run `database/schema.sql` to preload data, or let `DataInitializer` auto-populate it on first launch).*
6. In NetBeans, right-click `ebdp-backend` -> **Run** (or press `F6`).
7. Open your browser and navigate to:
   ```
   http://localhost:8080/
   ```

### Option B: Running from Terminal / Command Prompt
1. Ensure Java (JDK 17 or higher) and Maven are in your PATH.
2. In terminal, navigate to the backend folder:
   ```bash
   cd "01 PROJECTS/EBDP/ebdp-backend"
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
   *(To run with zero-setup in-memory database without MySQL running, use: `mvn spring-boot:run -Dspring-boot.run.profiles=h2`)*
4. Open your browser to:
   ```
   http://localhost:8080/
   ```

---

## 🧪 Verification of Project Requirements & Test Cases

The implementation directly satisfies the test cases defined in **Table 10 (Chapter 5)** of the project report:

- **TC1 (Register with valid data)**: Accounts created with BCrypt password hash.
- **TC2 (Register with existing email)**: Returns error message; duplicate registration rejected.
- **TC3 (Login with valid credentials)**: User authenticated; redirected to role dashboard.
- **TC4 (Login with wrong password)**: Returns `401 Unauthorized` with message.
- **TC5 (Owner submits business)**: Business saved with status **PENDING** (BR1).
- **TC6 (Customer views pending business)**: Pending businesses filtered out from public directory (BR1).
- **TC7 (Admin approves business)**: Admin clicks Approve &rarr; status changes to **APPROVED** &rarr; immediately appears in search.
- **TC8 (Search by keyword)**: Real-time search by keyword against name and description.
- **TC9 (Filter by category)**: Businesses filtered accurately by category dropdown.
- **TC10 (Invalid rating)**: Ratings outside 1–5 rejected by validation (BR4).
- **TC11 (Duplicate review)**: Customers cannot submit duplicate reviews for the same business (BR3).
- **TC12 (Access admin page as customer)**: Non-admin access rejected with `403 Forbidden` / redirection.
