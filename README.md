# Incident Management System

A comprehensive, full-stack web application for managing IT incidents with SLA tracking, priority-based workflows, and role-based access control.

<img width="1943" height="1222" alt="Screenshot 2026-02-09 201717" src="https://github.com/user-attachments/assets/abe5819e-5d51-4360-836f-62b29642bc6e" />
<img width="2486" height="1226" alt="Screenshot 2026-02-09 201735" src="https://github.com/user-attachments/assets/acea98a3-6f6c-43e7-b3c2-a4514555815c" />
<img width="2188" height="1053" alt="Screenshot 2026-02-09 201745" src="https://github.com/user-attachments/assets/b018c0c5-8a62-447b-88a8-764af565c7f9" />
<img width="1872" height="667" alt="Screenshot 2026-02-09 201753" src="https://github.com/user-attachments/assets/1ab002bf-69ad-4a88-b029-db37185366af" />
<img width="1236" height="1224" alt="Screenshot 2026-02-09 201805" src="https://github.com/user-attachments/assets/e08adc01-a9af-4a75-a68a-10b4e747fe95" />
<img width="2115" height="1220" alt="Screenshot 2026-02-09 201833" src="https://github.com/user-attachments/assets/00738f07-0112-4b1e-bc91-99356b86b28c" />
<img width="2485" height="1215" alt="Screenshot 2026-02-09 201843" src="https://github.com/user-attachments/assets/d41f92e3-67c8-4c2e-a765-87b92c279549" />
<img width="630" height="1177" alt="Screenshot 2026-02-09 201905" src="https://github.com/user-attachments/assets/86eeaa14-87f2-4b51-ab07-40540001d564" />


## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Installation](#installation)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [API Endpoints](#api-endpoints)
- [Contributing](#contributing)
- [License](#license)

## Features

### Core Functionality
- **Incident Management** - Create, read, update, and delete incidents
- **Priority System** - Automatic priority calculation based on Impact × Urgency matrix
- **SLA Tracking** - Automated SLA deadline calculation and breach detection
- **Real-time Dashboard** - Interactive charts with Chart.js
- **Advanced Search** - Search by ID, title, description, or client
- **Comprehensive Reports** - Priority and status distribution analytics

### User Management
- **Role-Based Access Control** (RBAC)
  - **Operators**: Create and edit own incidents
  - **Managers**: Full system access, assign incidents, manage users
- **Secure Authentication** - Session-based login system
- **User Settings** - Profile management and password updates

### Client Management
- **Client Database** - Manage client organizations
- **Contact Information** - Track contact persons and details
- **Incident Linking** - Associate incidents with clients

### Advanced Features
- **Incident Escalation** - Operators can escalate to higher priorities
- **Comment System** - Internal and client-visible comments
- **Audit Trail** - Complete history of all incident changes
- **Responsive UI** - Modern, mobile-friendly interface
- **Status Workflow** - OPEN → IN_PROGRESS → ON_HOLD → RESOLVED → CLOSED

## Tech Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 4.0.2** - Application framework
- **Spring Data JPA** - Database abstraction
- **Hibernate 7.2.1** - ORM framework
- **MySQL 8.0** - Production database
- **H2 Database** - Development/testing (in-memory)

### Frontend
- **Thymeleaf** - Server-side templating
- **Chart.js** - Interactive charts and graphs
- **HTML5/CSS3** - Modern web standards
- **Vanilla JavaScript** - No frameworks, pure JS

### Tools & Build
- **Maven** - Dependency management
- **HikariCP** - Database connection pooling
- **Jakarta Validation** - Input validation

## Getting Started

### Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+
- Git

### Quick Start (Development)

```bash
# Clone the repository
git clone https://github.com/MarcoAbreu2002/incident-management.git
cd incident-management

# Run with H2 (in-memory database)
mvn spring-boot:run

# Access the application
open http://localhost:8080
```

**Default credentials:**
- Username: `operator` / Password: `operator123` (Operator role)
- Username: `manager` / Password: `manager123` (Manager role)

## Installation

### Option 1: MySQL Database (Production)

1. **Install MySQL 8.0**

2. **Create Database and User**
```sql
CREATE DATABASE incident_db;
CREATE USER 'incident_user'@'localhost' IDENTIFIED BY 'incident_password';
GRANT ALL PRIVILEGES ON incident_db.* TO 'incident_user'@'localhost';
FLUSH PRIVILEGES;
```

3. **Configure Application**

Edit `src/main/resources/application.properties`:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/incident_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=incident_user
spring.datasource.password=incident_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

4. **Add MySQL Dependency**

In `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

5. **Build and Run**
```bash
mvn clean install
mvn spring-boot:run
```

### Option 2: H2 Database

Already configured:
```bash
mvn spring-boot:run
```

Access H2 Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:incident_db`
- Username: `sa`
- Password: (leave empty)

## Usage

### Creating an Incident

1. Login with operator credentials
2. Click **"+ New Incident"**
3. Fill in the form:
   - **Title** (required)
   - **Description** (required, max 2000 chars)
   - **Impact** (HIGH/MEDIUM/LOW)
   - **Urgency** (HIGH/MEDIUM/LOW)
   - **Client** (optional)
4. Priority is calculated automatically
5. Click **"Create Incident"**

### Priority Calculation Matrix

| Impact ↓ / Urgency → | HIGH | MEDIUM | LOW |
|----------------------|------|--------|-----|
| **HIGH** | CRITICAL | HIGH | HIGH |
| **MEDIUM** | HIGH | MEDIUM | MEDIUM |
| **LOW** | HIGH | MEDIUM | LOW |

### SLA Timeframes

- **CRITICAL**: 4 hours
- **HIGH**: 8 hours
- **MEDIUM**: 24 hours
- **LOW**: 72 hours

### Manager Functions

- Assign incidents to operators
- Create/edit/delete any incident
- Manage users (create, edit, activate/deactivate)
- Manage clients
- View comprehensive reports
- System configuration

### Operator Functions

- Create new incidents
- Edit own incidents
- View all incidents
- Add comments
- Escalate incidents to higher priority
- Update profile and password

## Project Structure

```
incident-management/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/marco/incident/incident_management/
│   │   │       ├── config/
│   │   │       │   └── DataInitializer.java
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── DashboardController.java
│   │   │       │   ├── IncidentController.java
│   │   │       │   ├── UserController.java
│   │   │       │   ├── ClientController.java
│   │   │       │   ├── ReportsController.java
│   │   │       │   └── SettingsController.java
│   │   │       ├── model/
│   │   │       │   ├── Incident.java
│   │   │       │   ├── User.java
│   │   │       │   ├── Client.java
│   │   │       │   ├── Comment.java
│   │   │       │   ├── IncidentHistory.java
│   │   │       │   └── enums/
│   │   │       ├── repository/
│   │   │       │   ├── IncidentRepository.java
│   │   │       │   ├── UserRepository.java
│   │   │       │   ├── ClientRepository.java
│   │   │       │   ├── CommentRepository.java
│   │   │       │   └── IncidentHistoryRepository.java
│   │   │       ├── service/
│   │   │       │   ├── IncidentService.java
│   │   │       │   ├── UserService.java
│   │   │       │   ├── ClientService.java
│   │   │       │   ├── CommentService.java
│   │   │       │   └── IncidentHistoryService.java
│   │   │       └── IncidentManagementApplication.java
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── login.html
│   │       │   ├── dashboard.html
│   │       │   ├── incident-list.html
│   │       │   ├── incident-form.html
│   │       │   ├── incident-detail.html
│   │       │   ├── user-management.html
│   │       │   ├── user-form.html
│   │       │   ├── client-list.html
│   │       │   ├── client-form.html
│   │       │   ├── reports.html
│   │       │   └── settings.html
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## 🔌 API Endpoints

### Authentication
- `GET /login` - Login page
- `POST /login` - Authenticate user
- `GET /logout` - Logout

### Dashboard
- `GET /` - Redirect to dashboard
- `GET /dashboard` - Main dashboard

### Incidents
- `GET /incidents` - List all incidents
- `GET /incidents?search={term}` - Search incidents
- `GET /incident/{id}` - View incident details
- `GET /new` - New incident form
- `POST /incident/create` - Create incident
- `GET /incident/{id}/edit` - Edit incident form
- `POST /incident/{id}/update` - Update incident
- `POST /incident/{id}/delete` - Delete incident
- `POST /incident/{id}/status` - Change status
- `POST /incident/{id}/assign` - Assign to user
- `POST /incident/{id}/escalate` - Escalate priority

### Users (Manager only)
- `GET /users` - List all users
- `POST /users/create` - Create user
- `POST /users/{id}/update` - Update user
- `POST /users/{id}/toggle` - Activate/deactivate

### Clients
- `GET /clients` - List all clients
- `POST /clients/create` - Create client
- `POST /clients/{id}/update` - Update client
- `POST /clients/{id}/delete` - Delete client

### Reports
- `GET /reports` - View reports

### Settings
- `GET /settings` - Settings page
- `POST /settings/update-profile` - Update profile
- `POST /settings/change-password` - Change password

## 🎨 Key Features

### Automatic Priority Calculation
The system automatically calculates incident priority based on a proven Impact × Urgency matrix, ensuring consistent prioritization.

### SLA Management
- Automatic deadline calculation based on priority
- Visual indicators for SLA risk
- Breach detection and reporting
- Real-time compliance metrics

### Role-Based Security
- **Operators**: Limited to their own incidents
- **Managers**: Full system access
- Session-based authentication
