# IT Asset Management System

> Enterprise-grade IT Asset Management System built using Spring Boot, Spring Security (JWT), MySQL and REST APIs.

---

# Overview

The IT Asset Management System is a role-based enterprise application that manages the complete lifecycle of IT assets inside an organization.

The system supports three user roles:

- Employee
- Manager
- Admin

Employees can request assets, repairs, replacements and returns.

Managers approve or reject employee requests.

Admins perform operational activities like assigning assets, replacing damaged assets, repairing assets and approving asset returns.

The application follows a real-world workflow similar to ServiceNow, Freshservice and Jira Service Management.

---

# Features

## Authentication

- JWT Authentication
- Role Based Authorization
- Stateless Security
- BCrypt Password Encryption

---

## Employee

- Login
- View Dashboard
- View Assigned Assets
- View Request History
- Raise New Asset Request
- Raise Repair Request
- Raise Replacement Request
- Raise Return Request

---

## Manager

- View Pending Requests
- Approve Requests
- Reject Requests

---

## Admin

- Assign Assets
- Replace Assets
- Approve Return Requests
- Complete Asset Return
- Start Repair
- Complete Repair
- View Active Assignments
- Warranty Report
- Damaged Assets Report
- Dashboard

---

# Technology Stack

Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT
- Lombok
- Maven

Testing

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

Database

- MySQL

Architecture

- REST API
- Layered Architecture

---

# Project Architecture

```

Controller Layer

↓

Service Layer

↓

Repository Layer

↓

MySQL Database

```

The project follows a layered architecture.

## Controller

Responsible for

- Request Mapping
- Request Validation
- Returning HTTP Responses

Controllers never contain business logic.

---

## Service

Responsible for

- Business Rules
- Workflow
- Validation
- Transactions

This is the heart of the application.

---

## Repository

Responsible for

- Database Operations

Uses Spring Data JPA.

---

## Entity

Represents database tables.

Examples

- Employee
- Asset
- Request
- AssetAssignment

---

# User Roles

## Employee

Permissions

- Login
- View Dashboard
- View Own Assets
- View Own Requests
- Raise Requests

Cannot

- Approve Requests
- Assign Assets
- Start Repair
- Complete Repair

---

## Manager

Permissions

- Approve Requests
- Reject Requests

Cannot

- Assign Assets
- Repair Assets
- Replace Assets

---

## Admin

Permissions

- Assign Assets
- Replace Assets
- Start Repair
- Complete Repair
- Approve Returns
- Complete Returns
- View Reports
- Dashboard

---

# Authentication

Authentication is JWT based.

Every protected endpoint requires

Authorization

```

Bearer <JWT_TOKEN>

```

Authentication Flow

Employee

↓

Login

↓

JWT Generated

↓

JWT stored by Frontend

↓

JWT sent in Authorization Header

↓

Backend validates JWT

↓

Request Processed

The backend is completely stateless.

No HTTP Session is maintained.

---

# Database Entities

The application primarily consists of the following entities.

Employee

Stores employee details.

Asset

Stores asset inventory.

Request

Stores every request raised by employees.

AssetAssignment

Stores assignment history.

Every asset assignment is permanently stored.

Assignment history is never deleted.

---

# Asset Status

An asset can be in one of the following states.

AVAILABLE

Asset is available for assignment.

ASSIGNED

Currently assigned to an employee.

UNDER_REPAIR

Repair has started.

DAMAGED

Asset is permanently damaged.

RETIRED

Asset is retired from inventory.

---

# Request Status

A request can move through the following states.

PENDING_MANAGER

↓

PENDING_ADMIN

↓

APPROVED

↓

IN_PROGRESS

↓

COMPLETED

Additional status

REJECTED

ON_HOLD

Not every request type uses every status.

The lifecycle depends on the request type.


# Business Workflows

The system revolves around four major business workflows.

1. New Asset Request
2. Repair Request
3. Replacement Request
4. Return Request

Each workflow follows a strict approval process and business rules.

---

# Workflow 1 - New Asset Request

## Purpose

Used when an employee requires a new IT asset such as:

- Laptop
- Desktop
- Monitor
- Keyboard
- Mouse
- Software License
- Other supported asset categories

---

## Workflow

Employee

↓

Raise New Asset Request

↓

Request Status = PENDING_MANAGER

↓

Manager Reviews Request

↓

Approve

↓

Request Status = PENDING_ADMIN

↓

Admin Assigns Available Asset

↓

Asset Status = ASSIGNED

↓

Asset Assignment Created

↓

Request Status = COMPLETED

---

## Request Lifecycle

```
PENDING_MANAGER
        ↓
PENDING_ADMIN
        ↓
COMPLETED
```

---

## Asset Lifecycle

```
AVAILABLE
      ↓
ASSIGNED
```

---

## Business Rules

Employee can only request one asset at a time.

Employee cannot assign assets.

Manager cannot assign assets.

Admin must select an AVAILABLE asset.

Selected asset category must match requested category.

Example

Employee requested

Laptop

Admin cannot assign

Monitor

---

## Validation

Employee must exist.

Requested category must exist.

Manager approval required.

Asset must be AVAILABLE.

Asset category must match requested category.

---

## Frontend Behaviour

Employee Dashboard

Show

Request New Asset button

After submission

Show request inside

My Requests

Status

Pending Manager

After manager approval

Status

Pending Admin

After admin assignment

Status

Completed

Refresh

Assigned Assets

---

# Workflow 2 - Repair Request

## Purpose

Employee reports a damaged asset for repair.

The same asset is repaired and returned to the employee.

Ownership never changes.

---

## Workflow

Employee

↓

Raise Repair Request

↓

PENDING_MANAGER

↓

Manager Approves

↓

PENDING_ADMIN

↓

Admin Starts Repair

↓

Asset Status

UNDER_REPAIR

↓

Request Status

IN_PROGRESS

↓

Admin Completes Repair

↓

Asset Status

ASSIGNED

↓

Request Status

COMPLETED

---

## Request Lifecycle

```
PENDING_MANAGER
        ↓
PENDING_ADMIN
        ↓
IN_PROGRESS
        ↓
COMPLETED
```

---

## Asset Lifecycle

```
ASSIGNED
      ↓
UNDER_REPAIR
      ↓
ASSIGNED
```

---

## Business Rules

Only assigned assets can be repaired.

Employee must own the asset.

Another employee cannot repair someone else's asset.

Only one active request is allowed per asset.

Repair cannot start before manager approval.

Repair cannot be completed before repair starts.

Repair cannot be started twice.

Repair cannot be completed twice.

---

## Validation

Employee exists.

Asset exists.

Asset belongs to employee.

Asset status must be ASSIGNED.

No active request exists.

Manager approval completed.

---

## Frontend Behaviour

Employee

Show

Repair button

Only when

Asset Status = ASSIGNED

Hide button

AVAILABLE

UNDER_REPAIR

DAMAGED

RETIRED

Admin

Show

Start Repair

only for

PENDING_ADMIN

Show

Complete Repair

only after

IN_PROGRESS

---

# Workflow 3 - Replacement Request

## Purpose

Replacement is used when an asset cannot be repaired.

The old asset is permanently removed from active usage.

Employee receives another available asset.

---

## Workflow

Employee

↓

Raise Replacement Request

↓

PENDING_MANAGER

↓

Manager Approval

↓

PENDING_ADMIN

↓

Admin Selects Replacement Asset

↓

Old Assignment Closed

↓

Old Asset

DAMAGED

↓

New Asset

ASSIGNED

↓

New Assignment Created

↓

Request Completed

---

## Request Lifecycle

```
PENDING_MANAGER
        ↓
PENDING_ADMIN
        ↓
COMPLETED
```

---

## Asset Lifecycle

Old Asset

```
ASSIGNED
      ↓
DAMAGED
```

New Asset

```
AVAILABLE
      ↓
ASSIGNED
```

---

## Business Rules

Employee must own current asset.

Replacement asset must be AVAILABLE.

Replacement asset cannot be same asset.

Replacement asset cannot already be assigned.

Old assignment is automatically closed.

New assignment is automatically created.

---

## Validation

Employee exists.

Current asset exists.

Current asset belongs to employee.

Replacement asset exists.

Replacement asset available.

No duplicate active request.

---

## Frontend Behaviour

Employee

Show

Request Replacement

Only if

Asset Status = ASSIGNED

Admin

Dropdown

Available Assets

Do not display

Assigned Assets

Damaged Assets

Under Repair Assets

---

# Workflow 4 - Return Request

## Purpose

Employee returns an assigned asset.

Asset becomes available for future assignment.

---

## Workflow

Employee

↓

Raise Return Request

↓

PENDING_MANAGER

↓

Manager Approval

↓

PENDING_ADMIN

↓

Admin Approves Return

↓

Request Status

APPROVED

↓

Admin Completes Return

↓

Assignment Closed

↓

Asset AVAILABLE

↓

Request COMPLETED

---

## Request Lifecycle

```
PENDING_MANAGER
        ↓
PENDING_ADMIN
        ↓
APPROVED
        ↓
COMPLETED
```

---

## Asset Lifecycle

```
ASSIGNED
      ↓
AVAILABLE
```

---

## Business Rules

Employee must own asset.

Only assigned assets can be returned.

Return requires manager approval.

Admin approval required before completing return.

Assignment history is preserved.

Returned assets become AVAILABLE.

---

## Validation

Employee exists.

Asset exists.

Asset belongs to employee.

Asset assigned.

No duplicate active request.

Manager approval completed.

Admin approval completed.

---

## Frontend Behaviour

Employee

Show

Return Asset

Only when

ASSIGNED

Admin

Step 1

Approve Return

Step 2

Complete Return

After completion

Refresh

Inventory

Employee Dashboard

Assignment History

---

# Request Ownership Validation

Every Repair, Replacement and Return request validates ownership.

The backend checks whether the employee currently owns the asset through an ACTIVE assignment.

This prevents:

- Requesting repair for another employee's laptop
- Returning another employee's asset
- Requesting replacement for another employee's asset

Ownership is validated using the AssetAssignment table.

If validation fails:

HTTP 400

```
Asset does not belong to this employee.
```

This validation is one of the core security rules of the application.

# REST API Documentation

This section documents every REST API available in the application.

Each endpoint includes:

- Purpose
- Authorization
- HTTP Method
- Request Body
- Response
- Validation
- Business Rules
- Frontend Notes

---

# Authentication

## Login

### Endpoint

POST /auth/login

### Authorization

Public

### Purpose

Authenticates a user and returns a JWT token.

### Request

```json
{
    "email":"amit@company.com",
    "password":"password"
}
```

### Success Response

```json
{
    "token":"JWT_TOKEN"
}
```

### HTTP Status

200 OK

400 Bad Request

401 Unauthorized

---

# Employee Requests

---

# Raise New Asset Request

## Endpoint

POST /requests/new-asset

## Authorization

EMPLOYEE

## Purpose

Employee requests a brand-new asset.

### Request

```json
{
    "employeeId":1,
    "requestedCategory":"LAPTOP",
    "priority":"HIGH",
    "reason":"Need laptop for development."
}
```

### Success

201 Created

Returns

RequestResponseDTO

### Validation

Employee exists

Category exists

Reason required

### Business Rules

Status becomes

PENDING_MANAGER

Asset is NOT assigned yet.

Assignment happens only after

Manager Approval

+

Admin Assignment

### Frontend Notes

After success

Refresh

My Requests

Dashboard

---

# Raise Repair Request

## Endpoint

POST /requests/repair

## Authorization

EMPLOYEE

### Request

```json
{
    "employeeId":1,
    "assetId":10,
    "priority":"HIGH",
    "reason":"Laptop screen damaged."
}
```

### Validation

Employee exists

Asset exists

Employee owns asset

Asset status

ASSIGNED

No active request exists

### Success

201 Created

### Failure

400

Asset does not belong to this employee.

400

Asset must be assigned before this request can be created.

400

An active request already exists for this asset.

### Business Rules

Creates

PENDING_MANAGER

Repair has NOT started yet.

### Frontend

Show button only

Asset Status

ASSIGNED

---

# Raise Replacement Request

## Endpoint

POST /requests/replacement

## Authorization

EMPLOYEE

### Request

```json
{
    "employeeId":1,
    "assetId":10,
    "priority":"HIGH",
    "reason":"Laptop cannot be repaired."
}
```

### Validation

Employee exists

Asset exists

Employee owns asset

Asset assigned

No duplicate active request

### Success

201 Created

### Failure

400

Asset does not belong to this employee.

400

Asset must be assigned before this request can be created.

400

An active request already exists.

### Business Rules

Replacement asset is NOT selected here.

Admin chooses replacement later.

### Frontend

Employee only submits request.

No asset selection.

---

# Raise Return Request

## Endpoint

POST /requests/return

## Authorization

EMPLOYEE

### Request

```json
{
    "employeeId":1,
    "assetId":10,
    "reason":"Leaving company."
}
```

### Validation

Employee owns asset

Asset assigned

No active request

### Success

201 Created

### Business Rules

Status

PENDING_MANAGER

### Frontend

Hide button

if asset already has

Return Request

---

# Get Request By Id

## Endpoint

GET /requests/{id}

### Authorization

Authenticated

### Success

RequestResponseDTO

### Purpose

Retrieve single request details.

---

# History APIs

---

# My Asset History

GET /history/my-assets

Authorization

EMPLOYEE

Returns

EmployeeAssetHistoryDTO List

Purpose

Displays

Current Assignment History

Returned Assets

Assignment Dates

Expected Return Date

Returned Date

Assigned By

---

# My Request History

GET /history/my-requests

Authorization

EMPLOYEE

Returns

RequestHistoryDTO List

Purpose

Displays

Every request raised by employee.

Includes

New Asset

Repair

Replacement

Return

---

# Asset Allocation History

GET /history/asset/{assetId}

Authorization

ADMIN

MANAGER

Purpose

Displays complete ownership history.

Useful for audit.

---

# Active Assignments

GET /history/active-assignments

Authorization

ADMIN

Purpose

Returns

All ACTIVE assignments.

Used by

Dashboard

Reports

Admin

---

# Warranty Report

GET /history/warranty

Authorization

ADMIN

Purpose

Displays assets ordered by

Warranty Expiry

Used by dashboard.

---

# Damaged Assets Report

GET /history/damaged-assets

Authorization

ADMIN

Purpose

Returns

All DAMAGED assets.

---

# Dashboard APIs

---

# Employee Dashboard

GET /dashboard/employee

Authorization

EMPLOYEE

Returns

EmployeeDashboardDTO

Contains

Employee Details

Active Assignments

Recent Requests

Pending Request Count

Completed Request Count

Active Asset Count

### Frontend

Refresh after every workflow completion.

---

# Admin Dashboard

GET /dashboard/admin

Authorization

ADMIN

Returns

AdminDashboardDTO

Contains

Total Employees

Total Managers

Total Assets

Available Assets

Assigned Assets

Damaged Assets

Under Repair Assets

Pending Manager Requests

Pending Admin Requests

Warranty Report

Damaged Asset List

Active Assignment Count

---

# Manager APIs

---

# Pending Manager Requests

GET /manager/pending-requests

Authorization

MANAGER

Returns

Pending Requests

---

# Approve Request

PUT

/manager/requests/{requestId}/approve

Authorization

MANAGER

Request

```json
{
    "managerComments":"Approved"
}
```

### Success

Status becomes

PENDING_ADMIN

### Business Rules

Cannot approve

Completed Request

Rejected Request

Already Approved Request

---

# Reject Request

PUT

/manager/requests/{requestId}/reject

Authorization

MANAGER

Request

```json
{
    "managerComments":"Rejected"
}
```

### Success

Status

REJECTED

### Business Rules

Rejected requests can never continue.

---

# Admin APIs

---

# Pending Admin Requests

GET

/admin/pending-requests

Authorization

ADMIN

Returns

All requests waiting for Admin.

Used to

Assign

Repair

Replace

Return

---

# Assign Asset

POST

/admin/assign-asset

Authorization

ADMIN

Purpose

Completes NEW_ASSET workflow.

### Request

```json
{
    "requestId":1,
    "employeeId":1,
    "assetId":12,
    "assignedBy":"Admin",
    "expectedReturnDate":"2028-01-01",
    "comments":"Initial Assignment"
}
```

### Business Rules

Asset AVAILABLE

Category Match

Manager Approved

Creates Assignment

Asset ASSIGNED

Request COMPLETED

---

# Assign Replacement

PUT

/admin/replacement/{requestId}

Authorization

ADMIN

Purpose

Completes replacement workflow.

Business Rules

Old Assignment Closed

Old Asset DAMAGED

New Asset ASSIGNED

New Assignment Created

Request COMPLETED

---

# Approve Return

PUT

/admin/return/{requestId}

Authorization

ADMIN

Purpose

Approves return request.

Status

APPROVED

---

# Complete Return

PUT

/admin/return/complete/{requestId}

Authorization

ADMIN

Purpose

Completes return.

Effects

Assignment Closed

Asset AVAILABLE

Request COMPLETED

---

# Start Repair

PUT

/admin/repair/start/{requestId}

Authorization

ADMIN

Purpose

Starts repair.

Effects

Asset

UNDER_REPAIR

Request

IN_PROGRESS

---

# Complete Repair

PUT

/admin/repair/complete/{requestId}

Authorization

ADMIN

Purpose

Completes repair.

Effects

Asset

ASSIGNED

Request

COMPLETED


# DTO Reference & Frontend Integration Guide

This section explains every response object returned by the backend.

Frontend developers should directly map these DTOs to Angular interfaces.

---

# Authentication

## JWT Authentication

Every secured endpoint requires

Authorization Header

```
Authorization: Bearer <JWT_TOKEN>
```

Store JWT

Recommended

```
localStorage
```

or

```
sessionStorage
```

depending on project requirements.

---

# EmployeeDashboardDTO

Returned By

```
GET /dashboard/employee
```

Structure

```typescript
interface EmployeeDashboard {

    employeeId:number;

    employeeCode:string;

    employeeName:string;

    department:string;

    designation:string;

    activeAssetCount:number;

    pendingRequestCount:number;

    completedRequestCount:number;

    activeAssignments:ActiveAssignment[];

    recentRequests:RequestHistory[];
}
```

Frontend Usage

Dashboard Header

Employee Details

Statistics Cards

Recent Requests

Assigned Assets

---

# AdminDashboardDTO

Returned By

```
GET /dashboard/admin
```

Structure

```typescript
interface AdminDashboard{

    totalEmployees:number;

    totalManagers:number;

    totalAssets:number;

    availableAssets:number;

    assignedAssets:number;

    damagedAssets:number;

    underRepairAssets:number;

    pendingManagerRequests:number;

    pendingAdminRequests:number;

    activeAssignments:number;

    warrantyReport:WarrantyReport[];

    damagedAssetsList:DamagedAsset[];
}
```

Frontend Usage

Dashboard Cards

Charts

Reports

Inventory Summary

---

# RequestResponseDTO

Returned By

All Request APIs

Contains

```typescript
interface Request{

    requestId:number;

    employeeId:number;

    employeeCode:string;

    employeeName:string;

    assetId:number;

    assetCode:string;

    assetName:string;

    requestedCategory:string;

    requestType:string;

    status:string;

    priority:string;

    reason:string;

    managerComments:string;

    createdAt:string;

    updatedAt:string;
}
```

Used By

My Requests

Manager Requests

Pending Admin Requests

Request Details

---

# ActiveAssignmentDTO

Returned By

```
GET

/history/active-assignments
```

and

Employee Dashboard

Contains

```typescript
interface ActiveAssignment{

    assignmentId:number;

    employeeCode:string;

    employeeName:string;

    assetCode:string;

    assetName:string;

    category:string;

    assignedDate:string;

    expectedReturnDate:string;

    assignedBy:string;
}
```

---

# EmployeeAssetHistoryDTO

Returned By

```
GET

/history/my-assets
```

Purpose

Displays assignment history.

Useful for

Current Assets

Previous Assets

Returned Assets

---

# AssetAllocationHistoryDTO

Returned By

```
GET

/history/asset/{assetId}
```

Purpose

Shows

Who owned asset

When assigned

When returned

Audit trail

---

# WarrantyReportDTO

Returned By

```
GET

/history/warranty
```

Contains

Asset Details

Warranty Expiry

Days Remaining

Frontend

Sortable Table

Color Coding

Green

Yellow

Red

---

# DamagedAssetDTO

Returned By

```
GET

/history/damaged-assets
```

Contains

Damaged Assets

Reason

Status

Category

Frontend

Admin Report

Inventory Dashboard

---

# RequestHistoryDTO

Returned By

```
GET

/history/my-requests
```

Contains

```typescript
interface RequestHistory{

    requestId:number;

    requestType:string;

    assetCode:string;

    priority:string;

    status:string;

    reason:string;

    createdAt:string;

    updatedAt:string;
}
```

Used By

My Requests Page

Dashboard Recent Requests

---

# AssetAssignmentResponseDTO

Returned By

Assignment APIs

Contains

Employee

Asset

Assignment

Dates

Status

Used after

Assign Asset

Replace Asset

Return Asset

---

# AssetResponseDTO

Returned By

Repair APIs

Asset CRUD

Contains

Asset Information

Status

Category

Warranty

Condition

Location

---

# Common Enums

## Asset Status

```
AVAILABLE

ASSIGNED

UNDER_REPAIR

DAMAGED

RETIRED
```

---

## Request Status

```
PENDING_MANAGER

PENDING_ADMIN

APPROVED

REJECTED

IN_PROGRESS

COMPLETED

ON_HOLD
```

---

## Request Types

```
NEW_ASSET

REPAIR

REPLACEMENT

RETURN
```

---

## Asset Categories

Example

```
LAPTOP

DESKTOP

MONITOR

KEYBOARD

MOUSE

SOFTWARE
```

---

# HTTP Status Codes

## Success

```
200 OK

201 CREATED
```

---

## Client Errors

```
400 BAD REQUEST

401 UNAUTHORIZED

403 FORBIDDEN

404 NOT FOUND
```

---

## Server Error

```
500 INTERNAL SERVER ERROR
```

---

# Standard Error Response

Every exception returns

```json
{
    "timestamp":"2026-08-03T10:00:00",

    "status":400,

    "error":"BAD_REQUEST",

    "message":"Asset does not belong to this employee.",

    "path":"/requests/repair",

    "errors":{}
}
```

Frontend should always display

```
message
```

to the user.

Never expose

```
stacktrace
```

---

# Validation Messages

Examples

```
Employee does not exist.

Asset not found.

Asset must be assigned before this request can be created.

Asset does not belong to this employee.

An active request already exists for this asset.

Only requests pending admin action can be processed.

Repair must be IN_PROGRESS before it can be completed.

Replacement asset cannot be the same as the current asset.

Selected asset does not belong to requested category.
```

Display these directly inside Snackbar / Toast.

---

# Frontend Routing Suggestion

```
Login

Dashboard

Assets

My Assets

My Requests

New Request

Manager

Pending Requests

Admin

Pending Requests

Assignments

Inventory

Warranty Report

Damaged Assets

Reports
```

---

# Recommended Angular Folder Structure

```
app/

    components/

    pages/

    services/

    guards/

    interceptors/

    models/

    enums/

    shared/

    layouts/

    auth/

    dashboard/

    requests/

    assets/

    manager/

    admin/

    reports/
```

---

# API Service Recommendation

Create separate Angular services.

```
AuthService

DashboardService

AssetService

RequestService

HistoryService

ManagerService

AdminService
```

Do not place every API inside one service.

---

# State Refresh Strategy

After successful API calls, refresh affected data immediately.

Examples

After Assign Asset

Refresh

- Dashboard
- Active Assignments
- Pending Requests

After Complete Repair

Refresh

- Dashboard
- My Assets
- Active Assignments

After Return Completion

Refresh

- Inventory
- Employee Dashboard
- Assignment History

After Replacement

Refresh

- Employee Dashboard
- Active Assignments
- Damaged Assets
- Inventory


# Frontend Development Guide

This section explains exactly how the frontend should be built.

It covers

- Angular Architecture
- Routing
- Components
- Role Based Navigation
- API Flow
- Screen Flow
- UI Suggestions
- Development Order

---

# Technology Stack

Recommended

Angular 20

Angular Material

TypeScript

RxJS

Angular Router

JWT Authentication

HTTP Interceptor

Reactive Forms

Chart.js (Dashboard)

ngx-toastr (Notifications)

---

# Overall Application Flow

```

Login

↓

Dashboard

↓

Employee
Manager
Admin

↓

Role Based Navigation

↓

Feature Modules

↓

Logout

```

---

# Role Based Navigation

## Employee

Menu

```
Dashboard

My Assets

My Requests

Raise Request

Logout
```

---

## Manager

Menu

```
Dashboard

Pending Requests

Logout
```

---

## Admin

Menu

```
Dashboard

Pending Requests

Assignments

Inventory

Warranty Report

Damaged Assets

Logout
```

---

# Authentication Flow

```
Login

↓

POST

/auth/login

↓

JWT

↓

Store Token

↓

Redirect Dashboard

↓

Interceptor adds

Authorization Header

↓

Protected APIs
```

---

# Route Structure

```
/

login

/dashboard

/assets

/my-assets

/my-requests

/request/new

/request/repair

/request/replacement

/request/return

/manager/pending

/admin/pending

/admin/inventory

/admin/assign

/admin/replacement

/admin/warranty

/admin/damaged
```

---

# Suggested Angular Modules

```
AuthModule

DashboardModule

RequestModule

AssetModule

ManagerModule

AdminModule

SharedModule
```

---

# Shared Components

```
Navbar

Sidebar

Footer

Confirmation Dialog

Loading Spinner

Snackbar

Error Dialog

Page Header

Statistics Card

Data Table

Status Badge
```

---

# Authentication Module

Pages

```
Login Page
```

Components

```
Login Form

Password Field

Remember Me

Login Button
```

API

```
POST

/auth/login
```

Store

JWT

Role

Employee Details

---

# Dashboard Module

## Employee Dashboard

Cards

```
Active Assets

Pending Requests

Completed Requests
```

Tables

```
Active Assignments

Recent Requests
```

Quick Actions

```
Request Asset

Repair

Replacement

Return
```

---

## Manager Dashboard

Cards

```
Pending Requests

Approved Today

Rejected Today
```

Table

```
Pending Manager Requests
```

---

## Admin Dashboard

Cards

```
Employees

Managers

Assets

Assigned

Available

Damaged

Under Repair

Pending Manager

Pending Admin
```

Charts

```
Asset Distribution

Request Status

Category Distribution
```

Tables

```
Warranty Report

Damaged Assets
```

---

# My Assets Page

Display

```
Asset Card

Asset Name

Category

Serial Number

Warranty

Assigned Date

Expected Return

Status
```

Buttons

```
Repair

Replacement

Return
```

Visibility Rules

Repair

Only when

ASSIGNED

Replacement

Only when

ASSIGNED

Return

Only when

ASSIGNED

---

# My Requests Page

Table

```
Request ID

Request Type

Asset

Priority

Status

Created Date
```

Click

↓

Open

Details Dialog

---

# Raise Request Pages

Use

Reactive Forms

Separate Forms

```
New Asset

Repair

Replacement

Return
```

Validation

Required

Reason Length

Category

Priority

Disable Submit

Until Valid

---

# Manager Module

Pending Requests Table

Columns

```
Employee

Asset

Request Type

Priority

Reason

Status

Created Date
```

Buttons

```
Approve

Reject
```

Popup

Comments

API

```
Approve

Reject
```

Refresh table automatically.

---

# Admin Pending Requests

Display

```
Request Type

Employee

Asset

Priority

Status
```

Different actions based on request type.

---

## NEW_ASSET

Show

Assign Asset

Dialog

Available Assets Dropdown

Assigned By

Expected Return

Comments

Submit

---

## REPAIR

Show

Start Repair

If

Status

PENDING_ADMIN

After

Start

Button changes to

Complete Repair

---

## REPLACEMENT

Dialog

Available Assets

Replacement Asset Dropdown

Assigned By

Comments

Submit

---

## RETURN

Step 1

Approve Return

↓

Button changes

↓

Complete Return

---

# Inventory Page

Table

```
Asset Code

Asset Name

Category

Status

Condition

Warranty

Location
```

Search

Filter

Sort

Pagination

---

# Warranty Report

Table

```
Asset

Warranty Expiry

Remaining Days
```

Highlight

```
Green

Yellow

Red
```

---

# Damaged Assets

Table

```
Asset

Category

Status

Condition
```

---

# API Services

AuthService

```
login()

logout()

isLoggedIn()
```

---

DashboardService

```
getEmployeeDashboard()

getAdminDashboard()
```

---

RequestService

```
raiseNewAsset()

raiseRepair()

raiseReplacement()

raiseReturn()

getRequest()

getMyRequests()
```

---

HistoryService

```
getMyAssets()

getActiveAssignments()

getWarrantyReport()

getDamagedAssets()
```

---

ManagerService

```
getPendingRequests()

approve()

reject()
```

---

AdminService

```
getPendingRequests()

assignAsset()

replaceAsset()

approveReturn()

completeReturn()

startRepair()

completeRepair()
```

---

# HTTP Interceptor

Automatically attach

```
Authorization

Bearer JWT
```

Handle

```
401

↓

Logout

↓

Redirect Login
```

---

# Route Guards

EmployeeGuard

ManagerGuard

AdminGuard

Unauthenticated users

↓

Login

Unauthorized Role

↓

403 Page

---

# Loading Strategy

Every API

↓

Show Spinner

↓

Hide Spinner

↓

Update Screen

---

# Toast Notifications

Success

```
Request Created

Repair Started

Repair Completed

Asset Assigned

Replacement Assigned

Return Completed
```

Error

Show

Backend message

Exactly as received.

---

# Suggested Color Coding

Available

Green

Assigned

Blue

Pending

Orange

Under Repair

Purple

Completed

Green

Rejected

Red

Damaged

Dark Red

---

# Icons

Laptop

Desktop

Monitor

Keyboard

Mouse

Tools

Repair

Exchange

Replacement

Undo

Return

Clock

Pending

Check

Completed

---

# Suggested Development Order

Phase 1

Authentication

JWT

Interceptor

Guards

---

Phase 2

Employee Dashboard

My Assets

My Requests

Raise Requests

---

Phase 3

Manager Module

Pending Requests

Approve

Reject

---

Phase 4

Admin Dashboard

Pending Requests

Assignment

Repair

Replacement

Return

---

Phase 5

Reports

Warranty

Damaged Assets

Inventory

Search

Filtering

Charts

---

Phase 6

UI Polish

Animations

Responsive Design

Dark Mode (Optional)

Accessibility Improvements

---

# Responsive Design

Desktop

Sidebar + Tables

Tablet

Collapsible Sidebar

Mobile

Drawer Navigation

Cards instead of Tables

Sticky Bottom Actions

---

# Future Enhancements

The backend has been designed to support future enhancements without major structural changes.

Potential features include:

- Email notifications for approvals and rejections
- Real-time updates using WebSockets
- QR code asset tracking
- Barcode scanning for inventory
- Asset maintenance schedules
- Warranty expiry email reminders
- Audit log viewer
- File attachments for repair requests
- Employee profile management
- Admin user management
- Multi-office asset locations
- Asset depreciation reports
- Export reports to Excel/PDF
- Advanced analytics dashboard
- Notification center
- AI-powered asset recommendation system

---

# Project Status

## Backend

✅ Authentication

✅ Employee Management

✅ Asset Management

✅ Request Management

✅ Manager Approval Workflow

✅ Admin Workflow

✅ Assignment Management

✅ Repair Workflow

✅ Replacement Workflow

✅ Return Workflow

✅ Dashboard APIs

✅ Reports

✅ History APIs

✅ Validation

✅ Exception Handling

✅ JWT Security

✅ 410 Automated Tests Passing

Backend Status: **Production Ready**

---

# Frontend Goal

The frontend should consume the existing REST APIs without implementing business logic on the client side.

The frontend is responsible for:

- Displaying data
- Validating user input before submission
- Calling backend APIs
- Showing loading states
- Displaying success/error messages
- Refreshing affected views after successful operations

All business rules, validations, workflow transitions, and authorization decisions are enforced by the backend.
