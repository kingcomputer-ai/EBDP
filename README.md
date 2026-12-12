# Ethiopian Business Digital Platform (EBDP)

## Debre Birhan Smart Repair Service Management System

**Institution:** Debre Berhan University  
**College:** College of Computing  
**Department:** Computer Science  
**Project location:** Debre Berhan, Amhara Region, Ethiopia

## 1. Project overview

The Ethiopian Business Digital Platform (EBDP) project is being developed with a focused application module: the **Debre Birhan Smart Repair Service Management System**.

The system is intended to connect customers with verified repair technicians in Debre Berhan. Customers will be able to find technicians by repair category, submit repair requests, choose home or workshop service, receive cost estimates, schedule appointments, and follow repair progress.

**Project scope is repair-service management only.** Product selling, shopping-cart, and product-marketplace features are not part of this application.

## 2. Main user roles

| Role | Planned responsibilities |
|---|---|
| Customer | Create an account, search repair categories and verified technicians, submit and manage repair requests, choose a service mode, review estimates, track appointments and repair status, communicate with technicians, and review completed repairs. |
| Technician | Register and maintain a technician profile, select repair specializations, provide workshop and service-area details, manage availability, respond to requests, send estimates, update repair progress, and view completed jobs. |
| Administrator | Manage users and repair categories, verify technicians, moderate reviews and complaints, oversee requests and appointments, and view system reports. |

## 3. Repair categories

The planned categories include:

- Computer and laptop repair
- Mobile phone repair
- Television and electronics repair
- Refrigerator and washing machine repair
- Electrical services
- Plumbing services
- Vehicle and motorcycle repair
- Furniture repair
- Other repair services

## 4. Service modes

- **Home Service:** the technician visits the customer's specified service location.
- **Workshop Service:** the customer takes the item to the technician's selected workshop.

## 5. Main repair-request workflow

1. A customer selects a repair category and a verified technician.
2. The customer submits a repair request and selects Home Service or Workshop Service.
3. The technician accepts or rejects the request.
4. The technician sends a cost estimate.
5. The customer confirms or declines the estimate.
6. After confirmation, the technician performs the repair and updates its status.
7. The customer can review the technician after the repair is marked completed.

Planned repair statuses: `PENDING`, `ACCEPTED`, `ESTIMATE_SENT`, `CUSTOMER_CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`, and `REJECTED`.

## 6. Planned technology stack

- Java 17+
- Spring Boot 3
- Spring MVC
- Spring Data JPA / Hibernate
- Spring Security with role-based access control
- MySQL 8
- Maven
- Thymeleaf
- HTML5, CSS3, JavaScript, and Bootstrap 5

## 7. Planned application architecture

The backend will be organized into controller, service, repository, entity/model, DTO, security, configuration, and exception-handling layers. The web interface will provide separate customer, technician, and administrator dashboards.

The database design is planned around users, roles, customers, technicians, repair categories, technician specializations, repair requests, appointments, cost estimates, messages, notifications, reviews, complaints, and payment records.

## 8. Repository structure

```
EBDP/
├── database/
├── docs/
├── ebdp-backend/
└── ebdp-frontend/
```

The detailed source structure will be refined as the repair-service module is implemented.

## 9. Development status

This repository is being converted in stages to match the repair-service project scope. The project description and development plan are not evidence that every planned feature has already been implemented.

Implementation, database integration, security checks, and testing must be completed and verified before the project is described as fully operational. Test results and screenshots should reflect actual execution only.

## 10. Development branch

Development for this conversion is taking place on:

`repair-service-conversion`

The `main` branch is being kept unchanged during this work.

## 11. Development documentation

See [Step 1 — Development Environment Setup](docs/STEP-01-DEVELOPMENT-ENVIRONMENT.md) for the environment plan and repository workflow.
