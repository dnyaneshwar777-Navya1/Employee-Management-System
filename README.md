# Employee Management System – Backend

## Overview

Employee Management System is a Spring Boot REST API application designed to manage employees, departments, attendance, leave, payroll, authentication, and other employee-related operations.

## Technologies Used

* Java 17
* Spring Boot
* Spring Security
* JWT Authentication
* Spring Data JPA
* Hibernate
* REST API
* MySQL
* Maven
* Lombok
* ModelMapper

## Main Modules

* Employee Management
* Department Management
* Attendance Management
* Leave Management
* Payroll Management
* Dashboard Statistics
* Authentication & Authorization
* JWT Security
* Salary Slip Generation
* Reports

## Authentication

The application uses JWT-based authentication.

Supported roles include:

* ADMIN
* USER

After successful login, the JWT token is returned and must be supplied in the `Authorization` header:

`Bearer <token>`

## Backend Structure

```text
src/main/java/com/employee
│
├── controller
├── service
├── repository
├── entity
├── dto
├── security
├── exception
└── config
```

## Running the Application

### 1. Clone the repository

```bash
git clone <YOUR-BACKEND-REPOSITORY-URL>
```

### 2. Configure Database

Update your database configuration in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_management
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 3. Start the application

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main Spring Boot application from Eclipse/STS.

The backend normally runs on:

```text
http://localhost:8080
```

## API Base URL

```text
http://localhost:8080/api
```

## Frontend

The frontend is developed using React and communicates with this backend through REST APIs.

## Future Improvements

* Docker deployment
* AWS deployment
* CI/CD pipeline
* Microservices architecture
* Kubernetes deployment
* Monitoring with Prometheus and Grafana
