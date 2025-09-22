
# Core Banking System (CBS)

A **mini Core Banking System API** built with Spring Boot. It includes customer management, account handling, transaction processing, security, and asynchronous bulk operations.

## Features

* **Customer Management** – Create, read, update, and delete customers.
* **Account Management** – Manage customer accounts with balance tracking.
* **Transaction Processing** – Credit/debit transactions with automatic fee calculation.
* **Security** – JWT authentication with role-based authorization.
* **Bulk Operations** – Asynchronous bulk customer uploads via RabbitMQ.
* **API Documentation** – Swagger/OpenAPI documentation.
* **Database** – MariaDB with optimized queries.
* **Async Processing** – RabbitMQ integration for async operations.

## Tech Stack

* **Java**: 17+
* **Spring Boot**: 3.1.0
* **Spring Security**: JWT authentication
* **Spring Data JPA**
* **MariaDB**: 10.6+
* **RabbitMQ**: 3.8+
* **Springdoc OpenAPI**

## Quick Start

### Prerequisites

* Java 17 or higher
* Maven 3.6 or higher
* MariaDB 10.6 or higher
* RabbitMQ 3.8 or higher

### 1. Clone the Repository

git clone -b banking https://github.com/mgini-dev/interview-modules.git
cd core-banking-system
```
### 2. Database Setup

In MariaDB/MySQL, create the database and user:

```sql
CREATE DATABASE CBS_DB;

CREATE USER 'your_username_here'@'localhost' 
IDENTIFIED BY 'your_password_here';

GRANT ALL PRIVILEGES ON CBS_DB.* 
TO 'your_username_here'@'localhost';

FLUSH PRIVILEGES;
```

### 3. Configure Application

Edit **`src/main/resources/application.properties`**:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/CBS_DB
spring.datasource.username=your_username_here
spring.datasource.password=your_password_here
```

### 🏗 4. Build and Run

# Build the application
mvn clean install

# Run the application
mvn spring-boot:run

5. Access the Application

* **API Base URL**: `http://localhost:8080/cbs`
* **Swagger Documentation**: `http://localhost:8080/cbs/swagger-ui.html`

*(You can change the port in `application.properties`.)*

6. Default Admin User

The application creates roles automatically. Add an admin user manually:

```sql
INSERT INTO role (name) VALUES ('ADMIN'), ('USER');

INSERT INTO user (username, password_hash, email, role_id, created_at, updated_at) 
VALUES (
  'admin',
  '$2a$10$yourHashedPasswordHere',
  'admin@bank.com',
  1,
  NOW(),
  NOW()
);

* `ADMIN`: Full access to all endpoints.
* `USER`: Limited access to their own data.

7. Project Structure

cbs-project/
├── src/main/java/com/example/cbs_project/
│   ├── controller/     # REST API endpoints
│   ├── entity/         # Database models
│   ├── repository/     # Data access layer
│   ├── service/        # Business logic
│   ├── security/       # JWT authentication
│   └── queue/          # RabbitMQ messaging
├── src/main/resources/
│   └── application.properties  # Configuration
└── pom.xml            # Maven dependencies
