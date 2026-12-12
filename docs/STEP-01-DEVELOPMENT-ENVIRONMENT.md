# Step 1 — Development Environment Setup

Project: **Debre Birhan Smart Repair Service Management System**  
Parent platform: **EBDP (Ethiopian Business Digital Platform)**

## 1. Agreed development approach

- Continue the existing EBDP repository; do not create a separate project from scratch.
- Keep EBDP as the parent platform. The repair system will be an additional service module.
- Work on the `repair-service-conversion` branch. The `main` branch remains unchanged.
- Use browser-based tools where possible; do not require local software installation for the initial GitHub editing workflow.
- Preserve the agreed stack: Java 17, Spring Boot, Spring MVC, Spring Data JPA, Spring Security, MySQL 8, Maven, Thymeleaf, HTML5, CSS3, JavaScript, and Bootstrap 5.

## 2. Accounts and browser tools

The following are accessed through a web browser:

| Tool | Purpose |
|---|---|
| GitHub | Source code, branches, commits, and code review |
| GitHub Codespaces (if enabled for the account) | Cloud development environment and terminal |
| Render | Later deployment of the Spring Boot backend and hosting configuration |
| Vercel | Existing EBDP frontend deployment |

Sign in to GitHub and open the project branch:

https://github.com/kingcomputer-ai/EBDP/tree/repair-service-conversion

If GitHub Codespaces is available, it can provide a cloud workspace without installing an IDE on the laptop. Availability and usage limits depend on the GitHub account.

## 3. Required Java build environment

The application is planned for:

- JDK: Java 17
- Build tool: Maven (prefer the Maven Wrapper committed with the project)
- Framework: Spring Boot
- IDE: optional when using Codespaces; no local IDE is required for browser-based editing

When a terminal is available, verify the environment with:

```bash
java -version
```

Expected major version: **17**.

If Maven is installed in the environment, also run:

```bash
mvn -version
```

We will use the project's Maven Wrapper (`./mvnw` or `mvnw.cmd`) once it is present, rather than relying on a separately installed Maven version.

## 4. Database plan

The target database is **MySQL 8**. The existing backend currently contains PostgreSQL configuration, so that will be changed in a later, dedicated database-configuration step. Do not remove or alter database files during Step 1.

A hosted MySQL option will be selected and configured only in Step 3. Render can run a self-managed MySQL service with persistent storage, but this is not the same as a Render-managed MySQL database; service cost, persistence, backups, and maintenance must be considered before deployment.

## 5. Step 1 completion checklist

- [ ] Confirm access to the existing EBDP GitHub repository.
- [ ] Confirm the `repair-service-conversion` branch is available.
- [ ] Choose the browser-based workspace (GitHub web editor or Codespaces, if available).
- [ ] If using Codespaces, verify that Java 17 is available in its terminal.
- [ ] Keep `main` unchanged.

## 6. Scope boundary

This step only prepares the development environment and confirms repository access. It does **not** create entities, change database configuration, implement authentication, or build dashboards. Those tasks belong to later steps and will not begin until Step 1 has been checked.

## 7. Important note about the final local demonstration

Browser-based editing avoids installing development tools during the initial work. However, the final requirement to run the complete application directly on a laptop may require a local Java runtime and a MySQL database, unless the demonstration is run entirely through a cloud-hosted environment. We will decide that deployment/run arrangement explicitly rather than pretending a cloud-only setup is a local installation.
