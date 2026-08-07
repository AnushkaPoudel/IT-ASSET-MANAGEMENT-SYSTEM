# IT Asset Management System

A full-stack IT Asset Management System built using **Spring Boot**, **Angular**, and **MySQL** to manage employees, IT assets, asset requests, assignments, repairs, returns, and reports through role-based access.

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security (JWT)
- Spring Data JPA
- MySQL
- Maven

### Frontend
- Angular 20
- Angular Material
- SCSS
- RxJS

## Features

- JWT Authentication & Role-Based Access
- Employee Management
- Asset Management
- Asset Assignment
- Asset Request Workflow
- Repair & Return Management
- Reports & Dashboard
- Admin, Manager & Employee Portals

---

## Project Structure

```
backend/
frontend/
database/
```

---

# Backend Setup

## 1. Clone Repository

```bash
git clone <repository-url>
```

## 2. Configure Database

Create a MySQL database.

Update:

```
backend/src/main/resources/application.properties
```

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/it_asset_management
spring.datasource.username=root
spring.datasource.password=your_password
```

## 3. Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on:

```
http://localhost:8080
```

---

# Frontend Setup

Install dependencies:

```bash
cd frontend
npm install
```

Run Angular:

```bash
ng serve
```

Frontend runs on:

```
http://localhost:4200
```

---

# Demo Credentials

## Admin

```
Email:
admin@itasset.com

Password:
Password@123
```

---

# Database Seeder

The project includes a database seeder that automatically inserts sample data on the first run.

It creates:

- Admin
- Managers
- Employees
- Assets
- Requests
- Asset Assignments

---

# Roles

### Admin

- Manage Employees
- Manage Assets
- Assign Assets
- Handle Requests
- View Reports

### Manager

- Approve/Reject Requests
- View Team
- Dashboard

### Employee

- Raise Requests
- View Assigned Assets
- Request Repairs
- Return Assets
- View History

---

# Build

Backend

```bash
mvn clean install
```

Frontend

```bash
ng build
```

---

# License

This project is developed for educational and learning purposes.