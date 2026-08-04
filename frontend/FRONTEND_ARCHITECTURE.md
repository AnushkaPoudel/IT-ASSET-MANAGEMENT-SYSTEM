# IT Asset Management System
# Frontend Architecture Guide

Version: 1.0

---

# Purpose

This document defines the frontend architecture for the IT Asset Management System.

The purpose of this document is to ensure:

- Maintainability
- Scalability
- Clean Architecture
- Backend Compatibility
- Consistent UI/UX
- Reusable Components

This frontend is designed specifically for the Spring Boot backend of this project.

The frontend MUST NOT change backend APIs.

Instead, the frontend should consume existing APIs.

---

# Technology Stack

Framework
---------
Angular 20

Language
--------
TypeScript

Styling
--------
SCSS

UI Library
----------
Angular Material

Charts
-------
Chart.js

Icons
-----
Bootstrap Icons

Notifications
-------------
ngx-toastr

Authentication
--------------
JWT

HTTP
----
Angular HttpClient

Routing
-------
Angular Router

State
-----
RxJS

---

# Design Principles

The application should follow these principles.

1. Reusability

Never duplicate components.

If two pages share similar UI,
extract it into a shared component.

---

2. Separation of Concerns

Components

↓

Services

↓

Backend

Components must never contain business logic.

---

3. Single Responsibility

Every service should have one responsibility.

Example

EmployeeService

only manages employees.

---

4. Backend First

The backend is the source of truth.

Frontend validations are only for user experience.

Never rely on frontend validation alone.

---

5. DTO Compatibility

Every backend DTO should have an equivalent
TypeScript interface.

Naming should remain identical whenever possible.

Example

RequestResponseDTO

↓

request-response.model.ts

---

6. Role Based UI

The frontend should only display pages
available to the logged-in role.

Employee

Manager

Admin

The backend remains responsible for authorization.

---

7. Enterprise Standards

Avoid hardcoded values.

Avoid duplicated CSS.

Avoid duplicated HTTP requests.

Avoid duplicate business logic.

---

# Project Structure

src

│

├── app

│

├── core

├── shared

├── layouts

├── features

├── models

├── services

├── guards

├── interceptors

├── enums

├── utils

│

├── assets

│

├── environments

│

└── main.ts

---

# Core Module

The Core module contains singleton services.

Examples

Authentication

JWT

Interceptors

Global Services

Logger

Configuration

Core should only be loaded once.

---

# Shared Module

Contains reusable UI.

Examples

Buttons

Dialogs

Cards

Tables

Search Bar

Status Chip

Loading Spinner

Breadcrumb

Empty State

Pagination

No business logic belongs here.

---

# Feature Modules

The application is divided by business domains.

Features

Auth

Dashboard

Employee

Manager

Admin

History

Each feature should remain independent.

---

# Layouts

The application uses one reusable layout.

Layout

Sidebar

Header

Content

Footer (optional)

Only the menu changes
between Employee,
Manager,
Admin.

The layout component must not contain
business logic.

---

# Routing Strategy

/

↓

Login

↓

Role Detection

↓

Dashboard

↓

Feature Pages

Protected pages require authentication.

Unauthorized users should be redirected.

---

# Authentication Flow

Login

↓

Receive JWT

↓

Store JWT

↓

Interceptor adds Authorization header

↓

Backend validates JWT

↓

Role determines accessible routes

Token should never be manually added
inside services.

---

# HTTP Layer

Component

↓

Service

↓

HttpClient

↓

JWT Interceptor

↓

Spring Boot Backend

Components should never call HttpClient directly.

---

# Service Rules

One Angular service
per backend controller.

Example

AuthController

↓

AuthService

EmployeeController

↓

EmployeeService

AssetController

↓

AssetService

HistoryController

↓

HistoryService

---

# Model Rules

All DTOs should be mirrored.

Example

EmployeeResponseDTO

↓

employee-response.model.ts

Avoid generic "any".

Always use interfaces.

---

# Enum Rules

Mirror backend enums exactly.

AssetStatus

RequestStatus

Priority

Role

AssignmentStatus

RequestType

Never rename enum values.

---

# Error Handling

Backend returns

status

message

Frontend converts

↓

Toast Notification

Do not expose raw JSON to users.

---

# Loading

Every HTTP request should automatically
show a loading indicator.

Use an HTTP interceptor.

Avoid component-specific loading
unless required.

---

# Component Design

Pages should be small.

Large pages should be broken into

Header

Filters

Table

Dialogs

Cards

Charts

Each component should have
one responsibility.

---

# Reusable Components

Stat Card

Status Chip

Search Bar

Confirmation Dialog

Loading Spinner

Empty State

Data Table

Paginator

Breadcrumb

Profile Avatar

These components should be reused
throughout the project.

---

# Theme

Primary
#6F4BF2

Primary Hover
#5A3DE0

Primary Light
#EDE9FF

Success
#6DE3C0

Warning
#F8B84E

Error
#EF3350

Info
#4A90E2

Background
#F8F9FC

Surface
#FFFFFF

Text
#202124

Border
#E5E7EB

Use CSS variables.

Never hardcode colors.

---

# API Compatibility

Frontend must remain fully compatible
with the Spring Boot backend.

Do not modify backend APIs unless
absolutely necessary.

If additional data is needed,
prefer creating a dedicated backend endpoint
rather than making multiple inefficient calls.

---

# Performance

Lazy load feature modules.

Avoid duplicate API calls.

Reuse Observables.

Use OnPush change detection where appropriate.

Paginate server-side whenever possible.

---

# Coding Standards

Meaningful names

Small components

Reusable services

No duplicated code

Strong typing

Consistent formatting

Enterprise-level architecture

---

# Goal

The objective is to build a production-quality
Angular application that integrates seamlessly
with the existing Spring Boot backend while
maintaining clean architecture,
high reusability,
and long-term maintainability.
