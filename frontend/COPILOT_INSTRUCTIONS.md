# GitHub Copilot Instructions

## Project

IT Asset Management System

This project consists of:

Backend
- Spring Boot
- Java 21
- JWT Authentication
- MySQL
- 410 Passing Tests

Frontend
- Angular 20
- Standalone Components
- Angular Material
- SCSS
- RxJS
- Chart.js

---

## Read These Files First

Before generating any code, always read and follow:

1. BACKEND_API_REFERENCE.md
2. FRONTEND_ARCHITECTURE.md

These documents define the project architecture.

Do not ignore them.

---

## Backend Rules

The backend is considered COMPLETE.

Never modify backend endpoints.

Never invent new REST APIs.

Never rename DTO fields.

Never rename enums.

Always keep frontend compatible with backend.

Business logic belongs in Spring Boot.

The frontend should only consume backend APIs.

---

## Angular Rules

Use Angular 20.

Use Standalone Components.

Use strict TypeScript.

Never use "any".

Always use Angular Material.

Always use SCSS.

Prefer reusable components.

Keep components small.

Move business logic into services.

Use Observables correctly.

Avoid duplicate code.

---

## UI Rules

Use the project color palette.

Use Angular Material.

Responsive design is mandatory.

Desktop first.

Tablet compatible.

Mobile compatible.

Maintain consistent spacing.

Reuse cards, tables, dialogs and forms.

---

## Folder Rules

Follow FRONTEND_ARCHITECTURE.md exactly.

Do not create random folders.

Do not move files unless requested.

Use existing project structure.

---

## API Rules

Every backend controller should have exactly one Angular service.

Never call HttpClient directly from components.

Use interceptors.

Use guards.

Use environment variables.

---

## Code Quality

Generate production-quality code.

Avoid placeholders.

Avoid TODO comments.

Write clean TypeScript.

Use descriptive names.

Keep methods small.

Keep components focused.

Follow Angular best practices.

---

## General Rules

Never duplicate business logic.

Never duplicate UI components.

Always reuse existing shared components.

Always keep compatibility with the backend.

If unsure, ask instead of assuming.

## Approved Files

If a file has already been generated and reviewed, treat it as the source of truth.

Do not regenerate it unless explicitly instructed.

When generating new code:

- Reuse existing constants.
- Reuse existing interfaces.
- Reuse existing enums.
- Reuse existing services.
- Never duplicate functionality.
- Never modify previously approved files.