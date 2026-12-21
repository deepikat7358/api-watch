
# API Watch - System Architecture

## Architecture Style

API Watch follows a **Layered Modular Monolith Architecture**.

## High-Level Architecture Diagram

```mermaid
flowchart TD
    A[User] --> B[React Frontend]
    B -->|HTTP REST API + JWT| C[Spring Boot Backend]

    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(MySQL Database)]

    E --> H[Monitoring Scheduler]
    H --> I[API Health Check Engine]
    I --> J[External APIs]
    I --> E

    E --> K[Alert Service]
    K --> L[Email Notification]
```

## Architecture Components

### 1. React Frontend
- Provides the user interface.
- Handles registration and login.
- Displays dashboard, projects, APIs, alerts, and monitoring history.
- Communicates with backend REST APIs.

### 2. Spring Boot Backend
- Handles incoming REST API requests.
- Performs authentication and authorization using JWT.
- Contains the application's business logic.

### 3. Controller Layer
- Receives HTTP requests.
- Validates request data.
- Sends requests to the service layer.

### 4. Service Layer
- Implements business logic.
- Manages projects and monitored APIs.
- Processes monitoring results.
- Calculates uptime and manages alerts.

### 5. Repository Layer
- Communicates with the MySQL database using Spring Data JPA.

### 6. Monitoring Scheduler
- Automatically triggers API health checks.
- Tracks response time.
- Classifies API status as UP, DOWN, or SLOW.

### 7. Alert Service
- Processes DOWN and RECOVERY events.
- Sends email notifications.

### 8. MySQL Database
- Stores users, projects, monitored APIs, health-check history, and alert events.

## Deployment Architecture

```mermaid
flowchart TD
    A[User Browser] --> B[Frontend Container - Nginx]
    B --> C[Backend Container - Spring Boot]
    C --> D[MySQL Container]
    C --> E[External APIs]
    C --> F[Email Service]
```

## Architecture Summary

API Watch uses a modular monolith design where frontend, backend, monitoring, and database responsibilities are clearly separated.

Docker Compose manages the frontend, backend, and MySQL containers.
